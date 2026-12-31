# Matilda II integration

Source: tools/blockbench/matilda_ii/matilda_ii.bbmodel, copied from the saved Matilda_II.bbmodel. Re-export with tools/export_matilda_ii.py. All 2,489 cubes and the embedded texture are retained. The 56.84-unit wide model is scaled to 2.59 blocks; its tracks are grounded and its length centered. Gun pivot was corrected from a remote editor pivot to the barrel axis at its mount. No source animations were present: forward/reverse wheel loops were added for GeckoLib.

Uses shared tank crew controls, commander driving/gun toggle, gunner controls, fuel and reload HUD, inventory restrictions, projectile debug, hit sounds and armor penetration. Full turret rotation. Model-specific muzzle, commander seat and component bounds. Crew offsets are provisional pending in-game review.

Spawn item: arms_and_armistice:matilda_ii_spawn_egg in Ground Vehicles.
Ammo: arms_and_armistice:shell_2_pounder in Ammunition. Only this round is accepted in its ammunition slots. Projectile uses a scaled existing shell mesh/texture; its generated item icon reuses the existing shell icon. Both are placeholders until dedicated Blockbench ammunition assets are supplied. Caliber-based damage uses 40 mm, with distance-dependent penetration and damage.

## Specifications and gameplay approximations
The Tank Museum identifies the QF 2-pounder, 7.92 mm Besa, 16 mph maximum speed and armor ranging from 20 to 78 mm: https://tankmuseum.org/tank-nuts/tank-collection/matilda-ii/
Implemented forward speed 25.75 km/h, converted to blocks/tick. Reverse 6 km/h, reload 4 seconds, traverse 15 degrees/second, elevation -10/+20, directional armor 78/70/55 hull and 75 turret, roof/belly 20, and AP penetration 75 mm near / 40 mm at 1,000 blocks are gameplay approximations, not claimed verified historical measurements. Collision and damage volumes are simplified model fits.

## Sound research
Located actual Matilda II recording collection: https://www.zapsplat.com/sound-effect-packs/matilda-ii-infantry-tank/ and archival Matilda footage at https://www.awm.gov.au/collection/F04598 . No third-party sound files downloaded or included; existing shared vehicle audio remains a placeholder. Dedicated licensed audio integration remains pending acquisition. No War Thunder audio used.

## Validation
compileJava/processResources and resource/bone-reference validation. In-game visuals, sight positions and driving animations still require playtesting. No distributable JAR produced.
