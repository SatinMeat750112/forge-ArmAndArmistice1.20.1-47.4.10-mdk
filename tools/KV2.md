# KV-2

Source KV-2.bbmodel is preserved at tools/blockbench/kv2/kv2.bbmodel; exporter tools/export_kv2.py retains 4,799 cubes, embedded texture and authored forward/reverse/idle animations. Model scaled to 3.32 blocks wide, centered and grounded. 127 unique bones and 26 numerically sorted animation channels validated for GeckoLib. Original turret and gun pivots determine the muzzle transform.

Shared tank controls, commander driving/gun toggle, gunner controls, fuel/reload HUD, inventory restrictions, armor penetration and debug projectiles. Spawn item kv2_spawn_egg in Ground Vehicles. Dedicated shell_152mm AP ammunition in Ammunition, accepted by its ammunition slots. Shell mesh is a scaled existing shell and uses the existing texture/icon pending dedicated art. Existing direct-hit ballistic damage and caliber scaling apply; this addition does not introduce HE area explosions.

Specification reference: https://cdn.simba-dickie-group.de/downloads/300035375/300035375_KV-2_Beiblatt.pdf (Tamiya historical model insert: 152 mm M-10T, 3.32 m width, 34 km/h, 75 mm turret sides and 30 mm roof). Period recognition reference: https://stephentaylorhistorian.com/wp-content/uploads/2020/02/recognition-pictorial-manual-armored-vehicles.pdf .

Forward speed 34 km/h; reverse 6 km/h, 30-second reload, 8 degrees/second traverse, -5/+12 elevation, simplified hull 75/75/70 mm, turret 75 mm, roof/belly 30 mm and penetration 110 mm near /85 mm at 1,000 blocks are gameplay approximations, not a verified firing table. Caliber damage uses 152 mm. Collision volumes and crew positions are approximate pending in-game testing.

Audio search did not find a verified freely reusable original KV-2 engine/gun recording. Existing shared vehicle sounds remain placeholders; no War Thunder audio copied.

Validation: compileJava/processResources plus geometry/animation references and keyframe ordering. In-game playtesting remains required. No distributable JAR requested.
