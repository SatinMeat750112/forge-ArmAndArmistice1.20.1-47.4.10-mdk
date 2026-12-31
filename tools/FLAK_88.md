# Flak 88

Imported source: tools/blockbench/flak_88/flak_88.bbmodel, copied from the user's saved Flak 88.bbmodel. 225 textured cubes / 9 bones; export scale 3.5 with feet lifted 0.05 source units to ground. Original source is preserved. No authored animation clips were present; GeckoLib rotates gun_hull for traverse and gun for elevation, with valid idle animation clips.

Spawn from the ground-vehicles creative tab or /summon arms_and_armistice:flak_88. Right-click mounts the single exposed gunner; look to traverse/elevate, right-click fires. J selects standard 88 mm or HE 88 mm. Sneak-right-click while unoccupied opens ammunition inventory. Shift dismounts. No driving, engine, hatch, enclosed tank camera, or fuel requirement. Lower-right display shows emplacement and ammunition/reload status.

Uses the existing 88 mm AP projectile and HE 88 mm, shared ballistic drop, penetration, range damage, reload, debug-projectile controls, and claim protection. HE uses the restricted destructible-block rules. Uses existing mod cannon audio as a temporary shared sound; no third-party audio was downloaded or represented as an authentic Flak recording.

Reference: Office of the Chief of Ordnance, Catalog of Enemy Ordnance (1945), German p.111, reproduced at https://www.lonesentry.com/ordnance/2010/03/02/8-8-cm-flak-18-36-37-multi-purpose-gun/
Historical specification used: full traverse, -3 to +85 degree elevation, 15-20 rounds/minute. Implemented 80-tick (4-second, 15 rpm) reload. Manual traverse rate 16 degrees/second, scale, 100 health and zero armor for the exposed mount are gameplay approximations. Shared projectile velocity is gameplay-scaled; HE is impact-fuzed, not timed airburst. No towing implementation.

Component bounds approximate four outriggers, central pedestal, rotating mount and elevating barrel. Barrel muzzle is derived from the exported gun pivot and source forward endpoint. The idle gun stays fixed when vacant.

Validation: compileJava/processResources; model cube/bone hierarchy, texture and animation references, plus source/export pivot and muzzle agreement. Live gameplay verification remains pending.
