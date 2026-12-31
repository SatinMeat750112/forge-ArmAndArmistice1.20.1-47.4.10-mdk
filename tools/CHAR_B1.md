# Char B1

Saved Char B1.bbmodel retained under tools/blockbench/char_b1. Export with tools/export_char_b1.py. Preserves 3,639 cubes, texture and authored forward/reverse/idle animations. Scaled to 2.5 blocks wide and grounded. Validated 72 unique bones and 30 ordered animation channels.

N (rebindable Switch Char B1 Gun) selects 47 mm turret or 75 mm hull gun. Server checks rider identity and gun permissions; switching during reload is rejected. Selection is synchronized and saved. Shared reload timer deliberately prevents weapon switching from skipping a reload. 47 mm reload is 5 seconds, hull 75 mm is 8 seconds. Hull gun has elevation but no independent horizontal traverse: turn the vehicle to aim. Turret uses the existing shared aiming system. Active ammunition name appears in the shared HUD. Slots accept both shell_47mm and shell_75mm. Spawn item char_b1_spawn_egg in Ground Vehicles, 47 mm round in Ammunition. Ammunition art uses scaled existing shells as placeholders.

Source: Musée des Blindés https://museedesblindes.fr/les_chars/b1-bis/ documents 47/75 mm guns and 28 km/h. Tank Museum https://tankmuseum.org/tank-nuts/tank-collection/char-b-1-bis/ provides related B1 bis context. Model is labeled Char B1 by its author; implementation uses B1 bis-style armor as gameplay tuning rather than claiming exact subtype identification. Hull 60/55/50 mm, turret 56/46/46, roof/belly 25/20, reverse 6 km/h, turret traverse 15 degrees/second, reload and penetration values are approximations. Crew positions and component volumes require in-game review.

Shared fuel, crew controls, reload HUD, damage and penetration. The new network message bumps the Sherman channel protocol to 6, requiring matching mod versions on client/server. No command added.

Existing vehicle audio remains a placeholder. No third-party recordings copied. Build/resource validation performed; live gameplay remains unverified. No distributable JAR requested.
