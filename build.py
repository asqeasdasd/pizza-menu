"""Build against the installed Minecraft/Forge 1.7.10 using their real SRG API."""
import json
import lzma
import os
from pathlib import Path
import shutil
import subprocess
import tempfile
import hashlib
import urllib.request
import zipfile

ROOT = Path(__file__).resolve().parent
MODS = ROOT.parent
VERSION = MODS.parent
MC = VERSION.parent.parent
CACHE = Path(tempfile.gettempdir()) / ('pizza-menu-build-' + hashlib.sha256(str(ROOT).encode()).hexdigest()[:12])
TOOLS = CACHE / 'tools'
TOOLS.mkdir(parents=True, exist_ok=True)
config = json.loads((VERSION / (VERSION.name + '.json')).read_text(encoding='utf-8'))
libraries = []
for lib in config['libraries']:
    parts = lib['name'].split(':')
    group, artifact, version = parts[:3]
    path = MC / 'libraries' / group.replace('.', '/') / artifact / version
    name = artifact + '-' + version
    candidates = [path / (name + '.jar'), path / (name + '-universal.jar')]
    libraries.extend(p for p in candidates if p.exists())
forge = next(p for p in libraries if p.name.startswith('forge-'))
special = TOOLS / 'SpecialSource.jar'
if not special.exists():
    urllib.request.urlretrieve('https://repo.maven.apache.org/maven2/net/md-5/SpecialSource/1.8.5/SpecialSource-1.8.5-shaded.jar', special)
api = TOOLS / 'compile-api.jar'
if not api.exists():
    with zipfile.ZipFile(forge) as jar:
        (TOOLS / 'joined.srg').write_bytes(lzma.decompress(jar.read('deobfuscation_data-1.7.10.lzma')))
    seen = set()
    with zipfile.ZipFile(TOOLS / 'merged.jar', 'w') as out:
        for path in [VERSION / (VERSION.name + '.jar'), forge]:
            with zipfile.ZipFile(path) as src:
                for name in src.namelist():
                    if name not in seen and not name.startswith('META-INF/'):
                        out.writestr(name, src.read(name))
                        seen.add(name)
    subprocess.run(['java', '-jar', str(special), '-i', str(TOOLS / 'merged.jar'), '-o', str(api),
                    '-m', str(TOOLS / 'joined.srg'), '--kill-lvt', '--kill-generics', '-q'], check=True)
classes = CACHE / 'classes'
if classes.exists():
    shutil.rmtree(classes)
classes.mkdir(parents=True)
local_libs = TOOLS / 'lib'
local_libs.mkdir(exist_ok=True)
for dependency in libraries:
    target = local_libs / dependency.name
    if not target.exists():
        shutil.copyfile(dependency, target)
classpath = os.pathsep.join([os.path.relpath(api, ROOT), os.path.relpath(local_libs, ROOT) + '/*'])
subprocess.run([os.environ.get('JAVAC', 'javac'), '--release', '8', '-encoding', 'UTF-8', '-cp', classpath, '-d', os.path.relpath(classes, ROOT)]
               + [os.path.relpath(p, ROOT) for p in (ROOT / 'src/main/java').rglob('*.java')], cwd=ROOT, check=True)
output = MODS / 'pizza-menu-1.7.10-0.1.0.jar'
candidate = MODS / '.pizza-menu-build.tmp'
with zipfile.ZipFile(candidate, 'w', zipfile.ZIP_DEFLATED) as jar:
    jar.writestr('META-INF/MANIFEST.MF', 'Manifest-Version: 1.0\n\n')
    for base in [classes, ROOT / 'src/main/resources']:
        for path in sorted(base.rglob('*')):
            if path.is_file():
                jar.write(path, path.relative_to(base).as_posix())
with zipfile.ZipFile(candidate) as jar:
    if jar.testzip() is not None:
        raise RuntimeError('Built archive failed CRC validation')
with candidate.open('r+b') as completed:
    os.fsync(completed.fileno())
os.replace(candidate, output)
print('Built:', output)
