# M3 Stuart

Saved M3 Stuart.bbmodel and M3 Stuart Tan.bbmodel preserved under tools/blockbench/m3_stuart. Re-export with tools/export_m3_stuart.py. Standard mesh: 1,814 cubes, texture, authored forward/reverse/idle animations; animation keys sorted for GeckoLib. Scaled to 2.24 blocks wide and grounded. The tan texture is selectable with yellow dye; green dye restores the standard texture. Paint is synchronized and saved.

Shared tank controls, commander driving/gun toggle, gunner controls, fuel/reload HUD, inventory restrictions, armor/penetration and projectile debug. Model-specific muzzle and turret pivots. Approximate crew and component bounds require playtesting. Spawn item m3_stuart_spawn_egg in Ground Vehicles. Dedicated shell_37mm in Ammunition; accepts only this round in ammunition slots. Projectile geometry is a scaled existing shell with existing texture/icon pending dedicated ammunition art.

Sources: https://collectionswa.net.au/sites/default/files/2024-07/2%20-%20YOUR%20VIRTUAL%20VISIT%20-%20M3%20STUART%20TANK%20%28P%29.pdf documents the 37 mm gun and 58 km/h speed. https://www.nationalww2museum.org/visit/museum-campus/us-freedom-pavilion/vehicles-war/m3a1-stuart-tank supplies related M3A1 context, not an exact model identification.

Forward speed 58 km/h. Reverse 10 km/h, reload 3.5 seconds, traverse 24 degrees/second, elevation -10/+20, hull armor 38/25/25 mm, turret 38/25/25, roof/belly 13/10 and penetration 65 mm near / 35 mm at 1,000 blocks are simplified gameplay tuning, not a verified historical firing table. Caliber-based damage uses 37 mm. The L3 speed override is not inherited.

Audio research found a commercial M5A1 recording at https://sonniss.com/sound-effects/military-tanks-m5a1-stuart/ ; this is a different vehicle/engine and was not used. Shared vehicle sounds remain placeholders. No third-party audio downloaded or War Thunder audio copied.

Validation: compileJava/processResources, 167 unique bones and 18 chronologically ordered animation channels. In-game seat, aiming and animation playtesting remains necessary. No distributable JAR requested.
