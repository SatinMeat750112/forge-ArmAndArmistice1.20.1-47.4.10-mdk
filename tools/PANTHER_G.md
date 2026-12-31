# Panther G

Source: tools/blockbench/panther_g/panther_g.bbmodel, copied from the saved Panther G.bbmodel. 1,941 cubes, 97 bones, embedded 4096x4096 texture. No animation clips were authored; generated wheel loops and runtime GeckoLib turret, main gun, roof MG and bow MG controls. Export normalizes hull width to 3.27 blocks and track ground to Y=0. Original source is preserved. Hull MG pivot is corrected from the hull origin to the ball mount; roof pivot is aligned with its bore.

Ground vehicle tab: Panther G. /summon arms_and_armistice:panther_g. All current tank commander/gunner, fuel, inventory, main-gun, AP/HE and reload controls apply. Main gun consumes 75 mm shells or HE 75 mm (J).

Hold left mouse: fire both available MGs together as commander, without a weapon toggle. Roof MG requires the commander outside; hull MG also works inside or in the gunner position, but only within +/-12 degrees of forward. MG firing is independent of the commander's V cannon-enable toggle. Right-click still fires the cannon. Scroll forward enters gunner sight, scroll backward returns to exposed commander view. Repeated scroll events explicitly set the requested state instead of toggling it. G remains an alternate crew-position control. Keys can be rebound. Both consume dedicated 7.92 mm MG rounds (`round_792_mg`) from vehicle inventory first, then player inventory; creative does not consume ammunition. The ammo slots accept these rounds alongside cannon shells. Independent server cooldowns average 900 rpm per gun; no weapon fires without an authorized occupant. Both produce visible shared small-arms projectiles and muzzle flash and retain existing hit/headshot/penetration/claim rules. Firing ends on release; no latched firing state. Empty feedback is rate-limited.

Roof MG has independent 360-degree yaw, -10/+80-degree elevation; hull MG is limited to +/-12-degree yaw and -10/+15-degree elevation. These arcs, smoothing, 900 rpm and shared controls are gameplay choices for the user's two modeled MGs. A blocked hull-MG request consumes no ammunition and gives rate-limited forward-facing feedback. Normal attack/mining is suppressed while mounted so left-click firing does not punch or break blocks. A new keybinding ID provides the mouse default even when the previous U/middle mouse bindings was saved.

The model's roof gun is used rather than adding an unmodeled coaxial gun. Barrel positions follow the appropriate hull/turret transforms. Main cannon uses its own 75 mm penetration profile, approximate 160/120 mm over the existing range curve; 6-second reload is a gameplay setting.

Historical references:
- The Tank Museum: https://tankmuseum.org/tank-nuts/tank-collection/panther/ — KwK 42 L/70, 7.92 mm MG34 armament, 55 km/h speed, 80 mm armor.
- Wartime report: https://wp.lonesentry.com/articles/ttt_panther/index.html — early Panther armor details; G profile remains approximate.
Armor configuration: 80/50/40 mm hull, 55-degree frontal slope, 100/45/45 mm turret, 16 mm roof/belly. 55 km/h forward, 4 km/h reverse, 24-degree/s traverse and -8/+20 gun elevation. These are representative/gameplay parameters, not an exact simulation of every production vehicle.

Audio research: historical MG34 footage is cataloged at https://commons.wikimedia.org/wiki/File:Mg_34.ogv (War Department Enemy Weapons film). Panther recordings found at https://sonniss.com/sound-effects/panther-ausf-1943/ are commercial and for an Ausf. A. Neither recording was imported. Existing vehicle sounds and a vanilla temporary gunshot are used; no authenticity claim is made for them.

Validation: compileJava/processResources; cube/bone count, parent chains, all animation bone names and sorted timestamps, texture, gun pivots and both MG muzzle axes verified. Live gameplay testing remains pending.

Placeholder MG ammo: item texture textures/item/round_792_mg.png currently copies the existing cartridge icon. Replace this file when the final texture is ready. Flying rounds temporarily reuse the Mauser projectile geometry/texture and retain its small-arms ballistics. Kar98k ammunition is unchanged.
