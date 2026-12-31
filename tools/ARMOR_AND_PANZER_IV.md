# Panzer IV F2 and shared armor

Imported from Nicholas's `Panzer IV F2.bbmodel`, saved in Blockbench on 2026-10-09.
All 3,317 cubes, 88 bones, three textures and authored forward/reverse/idle clips are included.
The empty idle clip becomes a one-second loop. Geometry is translated to center the chassis
and ground the tracks; it is not rescaled. `tools/export_panzer_iv_f2.py` repeats the export.

## Controls and content

Find Panzer IV F2 in Ground Vehicles. It inherits Sherman's fuel, engine, gears, inventory,
aiming, gunner protection and crew switching. G switches driver/gunner; occupying the gunner
position enables the existing sight. It reuses the Sherman sight artwork and engine/cannon
sounds. The barrel and muzzle use the Panzer's measured pivots. Its gun consumes the existing
75 mm shell item. Other previously installed tanks retain their existing ammunition items.
Gray/light-gray dye selects default paint, yellow desert pink, and green summer stripes.

## Shared rules

`ArmorSystem` runs on the server for all library projectiles. It traces oriented hull and
turret boxes before damage, including vehicles outside their small movement collision box.
Boxes rotate with hull/turret yaw and chassis tilt. Front, side, rear, roof and belly have
separate thicknesses. An authored slope modifies the front plate normal.

Available penetration interpolates between near and far values with actual blocks traveled.
Effective thickness is nominal thickness divided by the cosine of the impact angle.
At the configured grazing angle the result is a ricochet; otherwise penetration must exceed
effective thickness. Failed hits produce feedback but remove no hull health. Ricochets consume
the projectile; they do not spawn a second bouncing projectile. Successful hits damage the
struck hull/front/turret section, and penetrating rear hits also damage the engine. Hull or
front component health reaching zero destroys any tank based on the Sherman class.
Existing component health is saved by the vehicle; projectile travel distance is saved too.

Vehicles covered: Sherman, Panzer IV F2, Tiger H1, T-34/85, T-34/57, Sd.Kfz.234,
Panzer II C, the existing `sdkfz_751` halftrack, Kübelwagen, and the Polish field gun.
Kübelwagen has no ballistic armor. The halftrack has an open roof, and the field gun only
has frontal shield protection. These use their existing health systems.
Weapons covered: all tank main guns, the field gun, Colt M1911, Model 10 pellets, and the
halftrack's existing weapon entry point. The field gun now uses the shared non-incendiary
projectile entity instead of a custom fireball. Shell visuals are reused for other calibers;
their penetration and damage profiles are independent.

## Sources and interpretation

This is a simplified gameplay model, not a historical ballistic solver. The penetration
curves, damage values, exact box bounds, grazing cutoffs, pistol/pellet steel equivalents,
and representative plate choices are tuning assumptions. They are not presented as direct
transcriptions of firing trials. No normalization, overmatch, spall, spaced armor, fragment
simulation, material hardness or internal ammunition explosion is modeled.

References consulted:

- [Spanish Army's El Goloso museum](https://ejercito.defensa.gob.es/materiales/otros/museo_carros/museo-carros.html?__locale=es): identifies the F2's 75 mm L/43 upgrade and distinguishes the later G's additional frontal armor.
- [U.S. War Department, Tactical and Technical Trends 27, June 1943](https://www.lonesentry.com/articles/ttt07/pzkw4.html): contemporary captured-Panzer-IV report; approximate 50 mm front and 30 mm side protection informed the F2 profile. Wartime reports contain uncertainties, including conflicting rear protection descriptions.
- [U.S. War Department, Tactical and Technical Trends 20, March 1943](https://wiki.lonesentry.com/articles/ttt07/panzer-iii-and-iv.html): describes the long KwK40 and reports long-range performance at a specified impact angle. Angle-specific trial results are not treated as normal-incidence numbers.
- [FM 17-12 Tank Gunnery, July 1944, reproduced penetration charts](https://www.lonesentry.com/blog/armor-penetration-tables.html): reference for ammunition distinctions and the dependence on range, angle and armor material.
- [U.S. Army ARMOR, November–December 1986](https://www.benning.army.mil/Armor/eARMOR/content/issues/1986/NOV_DEC/ArmorNovemberDecember1986web.pdf): Tiger armor discussion, including 100 mm frontal and approximately 80 mm turret-side protection.
- [The Tank Museum, T-34/85](https://tankmuseum.org/tank-nuts/tank-collection/t-34-85): supports distinguishing the enlarged, more protected turret and more powerful gun from the earlier vehicle.
- [The Tank Museum, Panzer II](https://tankmuseum.org/tank-nuts/tank-collection/panzer-ii/): distinguishes the museum's improved-armour F from earlier versions. This mod's C uses an early, unappliquéd gameplay profile.
- [Polish Army Museum, 37 mm wz.36](https://muzeumwp.pl/mwpedia/armata-przeciwpancerna-wz-36-kal-37-mm/): identifies the Bofors 37 mm family. The mod retains its existing `polish_wz_37` name; its weapon/shield tuning is provisional.

The Sd.Kfz.234 is treated as a 50 mm armed variant; the `sdkfz_751` identifier is treated as
the existing halftrack model. These identifications, Sherman variant and T-34 plate details
are representative assumptions, not claims that the custom meshes reproduce a precise serial number.

Current near/far normal-incidence gameplay penetration (mm, far point 1,000 blocks):
Sherman 92/60; F2 116/82; Tiger 140/112; T-34/85 130/95; T-34/57 110/75;
Sd.Kfz.234 90/60; Panzer II 35/10; field gun 55/30. Pistol is 2/0.5 at 100 blocks,
buckshot 0.8/0.1 at 60 blocks, halftrack MG 8/2 at 250 blocks. All are tunable estimates.

## Adding future content

1. Register a vehicle's entity ID and `ArmorProfile` through `ArmorSystem.register` during
   common setup. Unknown M4-based subclasses inherit Sherman armor until a profile is supplied.
   Unregistered unrelated entities retain ordinary Minecraft damage.
2. Give a new `ProjectileDefinition` an explicit `BallisticProfile` and register it with
   `ProjectileLibrary.register`. Launch through `ProjectileLibrary.launch` or `launchSpread`.
   The legacy constructor deliberately gives zero armor penetration, not tank-shell strength.
3. For a new tank gun override `getMainGunProjectile()` and, if needed, `getMainGunAmmunition()`.
   All new library projectiles automatically use the armor trace and damage resolver.

Static resource/API review performed. No Gradle build or gameplay run, per the user's preference.
