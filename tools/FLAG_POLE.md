# Flagpole and interchangeable flags

Find the Flag Pole and all 21 flag items in Misc. Items.

- Place a pole on solid ground. Placement uses the exact armor-stand yaw formula: faces the placer and snaps to 45-degree steps.
- Right-click the pole with a flag to install or change it. In survival, one new flag is consumed and the old flag is returned (or dropped if inventory is full).
- Right-click with an empty hand to raise or lower the flag. Clicking again reverses travel without jumping.
- Sneak-right-click with an empty hand to remove the flag.
- Break the pole to recover it and its flag in survival. Creative mode removes it without drops.

The saved Blockbench model is about 11.1 blocks tall; placement requires clear space for that height. Appearance and proportions are preserved.

Imported all current textures: measurement, white, France, Union Jack, Japan, United States, Fascist Italy, Italy, German Empire, Austrian Empire, Hungarian Empire, Russian Empire, Finland, Norway, Sweden, Canada, Ireland, Bangladesh, Switzerland, Netherlands and Luxembourg.

Original Flag_Raise and Flag_Lower animations take seven seconds. flag_sway loops every four seconds with the authored easing. Hoist height is synchronized so players joining later see the same flag position. Rotation, flag selection and hoist progress persist across saves.

The editable project is assets/arms_and_armistice/geo/flag_pole.bbmodel. Run tools/export_flag_pole.py to re-export the geometry, all 21 atlas textures and animations after editing. If adding/removing textures, update the variant lists as well.

Static JSON, animation references and local Forge/GeckoLib API inspection completed. No builds or gameplay tests run, as requested.
