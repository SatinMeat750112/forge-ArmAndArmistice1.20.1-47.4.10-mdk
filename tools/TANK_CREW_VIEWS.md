# Tank crew views

All tanks share two switchable roles: commander and gunner. The existing single-occupant capacity is unchanged.

- G: switch commander/gunner. No separate driver position.
- Commander: WASD driving; X retains engine toggle.
- Space: toggle commander inside/outside. Outside retains the exposed player pose and small arms access.
- Inside commander: first-person cupola-mounted periscope, independent mouse observation with limited vertical view, Blockbench commander viewport artwork. Third-person and handheld weapons are disabled inside.
- Gunner: automatic locked existing gunner sight, mouse commands mechanical traverse, right-click fires along actual barrel. Left-click no longer exits the sight.
- Commander line-of-sight artwork marks player look direction in both roles. In gunner view it moves separately from the scope zero to show traverse lag.
- Enclosed crew are hidden and protected from direct damage. Exposed commanders remain visible and vulnerable.

Original 64x64 Blockbench artwork is archived in tools/blockbench. Tiger's user-adjusted exposed seat is preserved. Other tanks use cupola seat profiles that may need visual tuning in-game.
