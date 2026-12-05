"""Migrate the original UI literals to Minecraft language keys; safe to run again."""
from pathlib import Path
import json
import re

root=Path(__file__).resolve().parent
mapping={}
for line in (root/'localization.tsv').read_text(encoding='utf-8').splitlines():
    key,ru,en=line.split('|')
    mapping[ru]='pizzamenu.'+key
for path in (root.parents[1]/'src/main/java/ru/pizzamenu').rglob('*.java'):
    if path.name in ('Dimensions.java','TeleportRequest.java','TeleportDimensionCommand.java'): continue
    source=path.read_text(encoding='utf-8')
    def replace(match):
        try: value=json.loads(match.group())
        except ValueError: return match.group()
        return 'Text.tr('+json.dumps(mapping[value])+')' if value in mapping else match.group()
    path.write_text(re.sub(r'"(?:[^"\\]|\\.)*"',replace,source),encoding='utf-8')
for locale,column in [('ru_RU',1),('en_US',2)]:
    path=root.parents[1]/'src/main/resources/assets/pizzamenu/lang'/(locale+'.lang')
    entries=dict(line.split('=',1) for line in path.read_text(encoding='utf-8').splitlines() if '=' in line and not line.startswith('#'))
    for line in (root/'localization.tsv').read_text(encoding='utf-8').splitlines():
        parts=line.split('|');entries['pizzamenu.'+parts[0]]=parts[column]
    names=dict(line.split('|',1) for line in (root/'dimension_names_ru.tsv').read_text(encoding='utf-8').splitlines())
    for line in (root.parents[1]/'src/main/resources/assets/pizzamenu/dimensions.txt').read_text(encoding='utf-8').splitlines():
        parts=line.split('\t')
        if len(parts)>1 and re.fullmatch(r'DIM-?\d+',parts[0]):
            id=parts[0][3:]
            entries['pizzamenu.dimension.'+id]=names.get(id,parts[1]) if locale=='ru_RU' else ('Overworld' if id=='0' else parts[1])
    path.write_text('\n'.join(key+'='+value for key,value in entries.items())+'\n',encoding='utf-8')
