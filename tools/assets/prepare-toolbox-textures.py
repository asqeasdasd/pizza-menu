"""Split the generated neutral sprite into tint and fixed-hardware layers."""
from pathlib import Path
from PIL import Image

root = Path(__file__).resolve().parent
sprite = Image.open(root / 'toolbox-square-generated.png').convert('RGBA').resize((32, 32), Image.Resampling.NEAREST)
body = Image.new('RGBA', sprite.size)
overlay = Image.new('RGBA', sprite.size)
for y in range(32):
    for x in range(32):
        r, g, b, a = sprite.getpixel((x, y))
        if not a:
            continue
        if max(r, g, b) - min(r, g, b) <= 16 and max(r, g, b) >= 38:
            gray = (r + g + b) // 3
            body.putpixel((x, y), (gray, gray, gray, a))
        else:
            overlay.putpixel((x, y), (r, g, b, a))
assets = root.parents[1] / 'src/main/resources/assets/pizzamenu/textures/items'
body.resize((64, 64), Image.Resampling.NEAREST).save(assets / 'toolbox_body.png')
overlay.resize((64, 64), Image.Resampling.NEAREST).save(assets / 'toolbox_overlay.png')
preview = body.copy()
for y in range(32):
    for x in range(32):
        r, g, b, a = body.getpixel((x, y))
        preview.putpixel((x, y), (r * 168 // 255, g * 75 // 255, b * 57 // 255, a))
Image.alpha_composite(preview, overlay).resize((64, 64), Image.Resampling.NEAREST).save(assets / 'toolbox.png')
