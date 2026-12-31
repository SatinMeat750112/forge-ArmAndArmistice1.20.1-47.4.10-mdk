# 14-inch naval gunnery

## Operator controls
- Link the station and guns with the Boat / Artillery Linking Tool (station first, then guns). Sneak-use with the tool unlinks a gun. Supports land and assembled ships; maximum 32 mounts.
- Normal right-click on the station seats the player and immediately enters mouse control. No station control menu is opened.
- Crouch-right-click opens only X/Z coordinate input. The player remains crouched while this editor is open; the server rejects coordinate changes outside this crouched session. Coordinates are saved for that operator/station session. Normal-click subsequently starts mouse aiming; use the aim-mode key to use the saved coordinates.
- At the ship helm, the Guns button enters the same mouse controls.
- Mouse aims; right-click fires; scroll zooms; Esc exits the camera; Shift dismounts.
- Rebindable mappings in Options > Controls > Naval gunnery: V toggles individual/volley; G cycles all guns / gun 1 / gun 2 / ...; R toggles mouse aim / saved coordinates. All linked guns are selected initially.
- Individual mode fires one ready barrel on a selected mount per click. Volley queues both barrels of all selected mounts, four ticks (0.2 seconds) apart. Each shot rechecks permissions, station/helm access, gun existence, obstruction, ammunition and barrel reload. Leaving control or disconnecting cancels outstanding shots. No threads or delayed chunk loads are created.
- Each barrel consumes one HC shell, except creative mode, and reloads independently for 45 seconds. Twin barrels have independent recoil timestamps.
- Land camera is raised 1.5 blocks from the previous position. Ship camera uses the whole craft's upper bounds +10 blocks, including non-colliding blocks, and follows ship translation/rotation/tilt. Local build bounds are cached until the part list changes.

## Shells and blast
The existing shell item ID is retained, now named 14-inch HC Shell. Its supplied mesh is scaled to a 0.3556-metre bore diameter. Metadata describes the 1,275-lb (about 578-kg) HC projectile.

Launch speed is 2,660 ft/s (about 811 m/s, 40.54 blocks/tick) with gravity 9.81 m/s² (0.024525 blocks/tick²), assuming one block/metre. Solver and actual projectile use the same constants. This is a simplified vacuum trajectory; drag is not simulated. Maximum targeting range remains 512 loaded blocks, a gameplay/performance limit rather than historical range. Camera targeting compensates for the raised viewpoint when aiming guns.

Dispersion is centered around the aim point, grows with range, and is capped at the requested 20-block radius. Each sampled point uses terrain surface height. Intervening solid blocks/entities can intercept the shot. Swept collision detonates on first solid impact. Water alone does not trigger a burst, retaining the requested solid-impact fuse behavior.

The previous player-selected 5/10-block crater size is removed. Minecraft's blast-energy/resistance rays provide obstruction and material shielding; a second filter bounds soft-ground craters to 6 blocks and rock/cobblestone to 3 blocks, with half-radius depth. Entity blast reach is bounded at 12 blocks, with vanilla distance/exposure attenuation. These are gameplay approximations, **not historical crater or lethal-radius claims**. Unbreakable/claimed blocks remain protected. Existing tank HE material restrictions are unchanged.

Ship damage remains strongest for direct hits and is absorbed by armor and intervening hull sections. Thick armor has increased resistance to HC blast. No additional full-terrain scan is needed for crater filtering, and naval projectile/camera traces stop at unloaded chunks.

## Historical sources and limits
- Texas Parks and Wildlife, *Battleship Texas — 1945*: 1,275-lb HE projectile and one round every 45 seconds: https://texashistory.unt.edu/ark:/67531/metapth661726/m2/1/high_res_d/TXPUB_00449.pdf
- NARA Bureau of Ordnance finding aid, OP 1167 (5 May 1944): 14-inch/45 HC range table, 2,660 ft/s, 1,275-lb projectile: https://www.maritime.org/doc/nara/ordnance.php

No claim is made that a fixed Minecraft crater reproduces a real naval shell explosion. Soil, impact conditions, fuzes and structures all affect real results. Audio still uses a Minecraft explosion placeholder; no verified historical recording has been imported. The current gun/station model has no authored animation clips, so aiming and recoil are procedural; the supplied artillery marker animation is retained.

Validation includes ballistic trajectories/dispersion, immediate impact, material-filtered craters, armor/direct-hit differences, per-barrel reload persistence, crouched coordinate authorization, seated mouse entry, staggered volley timing, camera height on non-colliding ship blocks, moving chairs and packet roundtrips. Client camera/input visuals still need a restarted in-game check.

## Yamato 46 cm triple mount
The saved `46cm Yamato Gun.bbmodel` is imported unchanged in scale: 61 elements, seven bones, embedded 128x128 texture. Separate `gun_left`, `gun_center`, and `gun_right` bones receive procedural elevation and independent recoil; the source has no authored animation clips. No new sound recording is bundled.

Registry IDs: `yamato_gun_46cm` and `shell_460mm`. Both appear in the mod creative inventory. Craft the mount with three dispensers above six iron blocks; craft a shell with four iron blocks surrounding gunpowder. The mount drops itself when mined with an appropriate pickaxe.

Use the same linking tool, station/helm controls, crouched X/Z editor, and V/G/R mode keys. Mixed Texas/Yamato stations are supported. Individual fire cycles ready barrels/mounts; volleys schedule three rounds per Yamato mount and two per Texas mount, 0.2 seconds apart. A Yamato barrel reloads independently for 40 seconds and accepts only 46 cm ammunition. Existing 14-inch saves and two-barrel reload arrays remain readable.

The baseline launch speed is 780 m/s with the same gravity and loaded-chunk/512-block gameplay range limit. The HE round currently uses a scaled placeholder projectile/icon, not a newly authored shell model. Blast power 7.5, soft-ground crater cap 8 blocks and rock cap 4 blocks are bounded gameplay approximations; shielding and ship armor still apply. This is not a complete AP/HE/fuze simulation.

Historical references: US Naval Technical Mission to Japan report O-45(N), *Japanese 18-inch Guns and Mounts* (1946), https://www.fischer-tropsch.org/primary_documents/gvt_reports/USNAVY/USNTMJ%20Reports/USNTMJ-200F-0384-0445%20Report%20O-45%20N.pdf ; Naval History and Heritage Command, *Death of Battleship Yamato*, https://www.history.navy.mil/about-us/leadership/director/directors-corner/h-grams/h-gram-044/h-044-3.html .

## Mechanical aiming limits
Texas twin 14-inch: elevation -5 to +15 degrees. Yamato triple 46 cm: -5 to +45 degrees. Both use approximate traverse +/-150 degrees relative to placement. Sources: https://www.navweaps.com/Weapons/WNUS_14-45_mk1.php and https://www.navweaps.com/Weapons/WNJAP_18-45_t94.php . These are mount arcs, not ship-specific superstructure firing masks. Model aiming clamps at the stops; final dispersed ballistic solutions outside the arc cannot consume ammunition or fire, including volleys. Ship attitude is handled in mount-local coordinates. Training speeds are unchanged.

## New naval mounts (November 2026)
Imported authored geometry and embedded textures from 15.5cm gun.bbmodel, 34cm Bismarck Gun.bbmodel and 14inch Prince of Wales Gun.bbmodel. The Bismarck filename is retained in source provenance; the in-game caliber is historically corrected to 38 cm. No authored animation tracks exist, so turret train, elevation and independent recoil use the existing procedural renderer. Prince of Wales barrel elements are separated into four runtime bones, preserving all 80 elements; the shared breech housings remain attached to the turret. The 15.5 cm muzzle centerlines and turret-ring axis correct the shared source pivots without rescaling geometry.

- Bismarck: two barrels, 380 mm HE, 820 m/s, 26-second independent reload, -5.5/+30 elevation, +/-145 traverse. https://www.navweaps.com/Weapons/WNGER_15-52_skc34.php
- Prince of Wales: four barrels, existing 356 mm HE ammo, 757 m/s, 30-second reload, -3/+40 elevation, +/-143 traverse (A-turret envelope). https://navweaps.com/Weapons/WNBR_14-45_mk7.php
- Japanese 15.5 cm: three barrels, 155 mm HE, 920 m/s, 12-second reload, -7/+55 elevation, +/-150 traverse. https://navweaps.com/Weapons/WNJAP_61-60_3ns.php

Reloads select documented rates, not full mechanical loading simulations. Dispersion and bounded blast footprints remain gameplay-scaled. Existing 512-block loaded-terrain range remains. New shell geometry and icons are placeholders based on existing HE assets. Network protocol 5 carries the fourth recoil timestamp; old two/three-barrel saves are retained. No new third-party sound assets were imported.
