from pathlib import Path
import json
from PIL import Image, ImageEnhance
here = Path(__file__).resolve().parent
root = here.parents[2]
names = json.loads((here / "sheet_names.json").read_text(encoding="utf-8"))
image = Image.open(here / "native_icons_sheet.png").convert("RGBA")
assert image.size == (2048, 2048), "Export at 2048 x 2048"
out = root / "src/main/resources/assets/arms_and_armistice/textures/item/model_icons"
icons = []
for index, name in enumerate(names):
    override = here / "overrides" / (name + ".png")
    if override.is_file():
        reference = Image.open(override).convert("RGBA")
        reference = reference.crop(reference.getchannel("A").getbbox())
        reference.thumbnail((240, 240), Image.Resampling.LANCZOS)
        icon = Image.new("RGBA", (256, 256))
        icon.alpha_composite(reference, ((256 - reference.width) // 2, (256 - reference.height) // 2))
        icons.append((name, icon))
        continue
    x, y = index % 4 * 512, index // 4 * 512 - 64
    icon = image.crop((x, y, x + 512, y + 512))
    box = icon.getchannel("A").getbbox()
    assert box and box[0] > 2 and box[1] > 2 and box[2] < 510 and box[3] < 510, f"Clipped or empty icon: {name}"
    icon = icon.resize((256, 256), Image.Resampling.LANCZOS)
    # Lift midtones without clipping pale paint or changing transparent edges.
    alpha = icon.getchannel("A")
    curve = [round(255 * (value / 255) ** 0.65) for value in range(256)]
    icon = icon.convert("RGB").point(curve * 3).convert("RGBA")
    icon = ImageEnhance.Brightness(icon.convert("RGB")).enhance(2.0).convert("RGBA")
    # Slightly darken the doubled-brightness result, preserving its highlight clipping.
    icon = icon.convert("RGB").point([round(value * 0.9) for value in range(256)] * 3).convert("RGBA")
    icon.putalpha(alpha)
    icons.append((name, icon))
out.mkdir(parents=True, exist_ok=True)
for name, icon in icons:
    icon.save(out / (name + ".png"))
print(f"Wrote {len(icons)} native Blockbench icons")
