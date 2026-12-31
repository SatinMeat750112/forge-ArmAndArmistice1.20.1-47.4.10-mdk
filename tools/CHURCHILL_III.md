# Churchill III

Imported saved OneDrive/Documents/Churchill III.bbmodel (2026-11-07 15:55) into tools/blockbench/churchill_iii. Re-export with tools/export_churchill_iii.py. All 3,218 cubes and embedded texture retained. Authored Blockbench scale retained (16 model units per block), approximately 4.389 blocks wide; grounded and centered. Seats, muzzle, chassis pivots and movement footprint resized together. Hitbox margin remains 0.01 block. Latest save includes authored forward, reverse and idle animations, imported into GeckoLib with all rotation keyframes retained. Wheel axle correction remains applied. Geometry and 355 element hitboxes share the updated normalization and runtime pivots.

Ground Vehicles: Churchill III. Ammunition: QF 6-pounder AP Shell; existing 57 mm HE accepted. Shell geometry/icon and vehicle audio reuse existing assets as placeholders. Shared commander driving, cannon toggle, crew camera, reload/fuel HUD, inventory, projectile debug, range damage and penetration systems apply. Collision, projectile armor and debug outlines use 355 named Blockbench elements, including authored group/element rotations and inflate, plus 0.01 block on every face. Generic decorative cubes are excluded as on Panzer IV. Pose transforms are cached. Re-export with tools/export_churchill_iii_hitboxes.py. Armor thickness remains assigned gameplay data, not inferred from mesh thickness. Commander seat and sights require in-game review. Hull machine-gun mesh remains visual only.

## Reference and tuning
The Norfolk Tank Museum identifies Churchill III/IV as early 6-pounder-equipped tanks: https://norfolktankmuseum.co.uk/ordnance-qf-6-pounder/
The Tank Museum Churchill collection describes the development and lists 25 km/h: https://tankmuseum.org/tank-nuts/tank-collection/churchill-iv/
The historical US recognition manual identifies the 6-pounder Churchill: https://www.ibiblio.org/hyperwar/USA/ref/FM/PDFs/FM30-40.PDF

Implemented road speed 25 km/h. Reverse 4 km/h, four-second reload, 15 degree/second turret traverse, -10/+20 elevation, directional hull armor 89/76/50 mm, turret 89/76/76 mm, roof 19 mm and belly 16 mm, and penetration 110 mm near /75 mm at 1000 blocks are provisional gameplay tuning, not asserted exact historical measurements. No third-party sound files copied.

## Validation
Resource validation checks all exported cubes, unique bones, parent references, wheel-animation references and ammunition resources. compileJava/processResources checked separately. Live visual and driving verification remains required. No distributable JAR requested.
