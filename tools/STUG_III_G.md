# StuG III Ausf. G

Imported the latest textured converted Blockbench source into tools/blockbench/stug_iii_g. Re-export with tools/export_stug_iii_g.py. The source contains no animations; wheel forward/reverse loops are generated. Both regular and winter textures are retained. White dye selects winter; gray dye restores regular.

Uses shared tank crew controls, fuel, reload/ammunition HUD, inventory, damage and projectile systems. Spawn item: arms_and_armistice:stug_iii_g_spawn_egg. Ammunition: existing 75 mm shell. Casemate is fixed; only the gun mount traverses +/-10 degrees, elevation -6/+17. Commander and gunner seat offsets are provisional because the source contains no seat locators. Fitted component boxes are approximations to the model.

## References and assumptions
- Tank Museum: https://tankmuseum.org/tank-nuts/tank-collection/stug-iii/ — Ausf. G, 75 mm StuK 40, 40 km/h maximum road speed and 80 mm frontal armor.
- War Thunder vehicle data: https://wiki.warthunder.com/unit/germ_stug_III_ausf_G — supplemental gameplay reference for reverse speed (8 km/h), gun limits, 6.5 second reload and traverse rate. These values are game tuning, not independently verified historical measurements.
- Hull armor mapping 80/30/50 mm and fixed casemate behavior are modeled through the shared armor system. Roof, belly, geometric slope and component bounds are simplified gameplay approximations. Existing Panzer IV 75 mm projectile penetration data is reused.

## Audio
Searched for original StuG recordings. Sonniss lists a commercial StuG 40 library (https://sonniss.com/sound-effects/stug-40/); no license was purchased or audio copied. Wikimedia StuG demonstration videos were located but their license and usable audio could not be verified. Existing vehicle audio is retained as a placeholder, not represented as an authentic StuG recording. No War Thunder audio is included.

## Verification
compileJava and processResources. In-game visual/seat/animation testing remains necessary; no distributable JAR requested or produced.
