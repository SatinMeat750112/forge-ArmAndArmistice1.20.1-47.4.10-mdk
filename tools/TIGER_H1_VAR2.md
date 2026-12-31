# Tiger H1 VAR2

Imports the user-selected open VAR2 as a separate vehicle, retaining the original Tiger.
Includes the authored forward/reverse animations, neutral idle, and current regular texture.
Yellow dye selects desert, green forest, gray/light gray restores regular. The source has one unique atlas; camouflage uses the older Tiger atlases with per-cube UVs matched by UUID onto VAR2 geometry. Separate camouflage geometry differs only in UV mapping and texture resolution.

Inherits Sherman driving, fuel, inventory, G driver/gunner switching, automatic gunner sight and seated gunner invisibility/damage protection. Hull or front armor reaching zero destroys the vehicle. Uses the new 88 mm AP Shell item in the ammunition tab; its inventory art currently reuses the 75 mm shell. The spawn egg is in Ground Vehicles.

Muzzle and elevation/turret pivots are measured from the model. Armor envelopes fit 99% of solid mesh volume; fine accessories are excluded. Uses the shared Tiger armor and penetration tuning, including incidence and distance effects. Values are representative gameplay estimates, not a complete historical ballistic simulation.

Historical context and shared implementation references: ARMOR_AND_PANZER_IV.md. Primary reference: https://www.benning.army.mil/Armor/eARMOR/content/issues/1986/NOV_DEC/ArmorNovemberDecember1986web.pdf

Re-export assets with tools/export_tiger_var2.py. No builds or gameplay tests were run, per user preference.
