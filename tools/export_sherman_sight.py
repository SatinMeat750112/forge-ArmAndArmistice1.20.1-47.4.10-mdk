"""Export the saved Blockbench sight artwork without changing its pixels."""
from pathlib import Path
import base64
import json

ROOT = Path(__file__).resolve().parents[1]
ASSETS = ROOT / "src/main/resources/assets/arms_and_armistice"
source = ASSETS / "geo/sherman sight.bbmodel"
model = json.loads(source.read_text(encoding="utf-8"))
texture = model["textures"][0]
if (texture["width"], texture["height"]) != (128, 128):
    raise ValueError("Sight size changed: recalibrate the zero mark in ShermanSightClient first.")
image = texture["source"]
if not image.startswith("data:image/png;base64,"):
    raise ValueError("The sight must contain an embedded PNG texture.")
destination = ASSETS / "textures/gui/sherman_sight.png"
destination.parent.mkdir(parents=True, exist_ok=True)
destination.write_bytes(base64.b64decode(image.split(",", 1)[1], validate=True))
print(f"Exported {destination}")
