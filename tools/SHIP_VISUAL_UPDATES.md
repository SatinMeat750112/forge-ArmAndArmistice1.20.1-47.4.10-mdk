# Ship visual and helm updates

- The targeted moving-ship block has a dark shape outline, respecting terrain occlusion and interaction reach.
- Detached wrecks gradually pitch and roll; block count controls angular response, tilt limit and descent rate. The block distribution selects the heavier side. Visuals, picking and fitted collisions share transforms. This is a gameplay approximation, not rigid-body hydrodynamics.
- Dry-compartment ocean meshes are hidden locally without removing water blocks. Immutable section-indexed snapshots feed chunk workers. Updates are coalesced every four ticks, with at most eight section rebuild requests per tick. There can be a short mesh-update delay during movement. Flooding and departing ships restore water rendering.
- Signal light: right-click rotates in 22.5 degree steps; sneak-right-click cycles elevation from -45 to +45 degrees in 15 degree steps. The head pitches around the marked Blockbench light pivot. Works before and after assembly, retaining ownership/claim checks.
- Helm shows diesel percentage and remaining/capacity in fuel units, refreshed once per second. Each existing engine has 128 can slots, or 3200 units. Only engine inventories contribute; chests never fuel movement.
- Ship network protocol is now 7; both server and client need this build.

## Seabed settling
When a detached wreck contacts solid terrain, its pitch/roll ease toward level while maintaining its lowest contact height. Collision checks reject poses that penetrate terrain. After 1200 consecutive stationary server ticks on solid support, it restores to the world block lattice. Translation or tilt resets the timer.

Restoration snaps yaw to the nearest 90 degrees and preserves the wreck center horizontally and its original one-block-per-part lattice; pitch/roll are leveled rather than rounding each element independently. All destinations are checked first for loaded chunks, build height, border, claim permissions, terrain and entities. At most two blocks of upward clearance correction are tried, and the resulting plan must retain support. Inventories and block-entity data are preserved. Blocked conversions retain the entity and retry every five seconds; they never overwrite terrain. Offline-owner wrecks wait if claim permissions require an online actor. This uses game time (60 seconds at 20 TPS), not wall-clock time while paused or unloaded.
Ship flooding and structural fatigue (2026-11-11)
- Missing machinery stops controls; losing the helm no longer marks the remaining hull as a sinking wreck.
- Water is conserved separately within sealed rooms and redistributed by world elevation. A breached room exchanges water gradually with the sea; other rooms retain their air.
- Lift depends on remaining submerged air displacement relative to structural mass, not the presence of machinery.
- Floodwater weight shifts pitch/roll. Movement collision and water-entry height calculations include inclination. Entry paths rebuild after edits or a five-degree inclination change, using the existing bounded geometry job.
- Automatic fatigue breakup requires >=40% assembled block loss and >=60% flooding for 200 ticks. A thinner interior cross-section is selected and detached blocks remain salvageable wrecks; inventories are retained. This is a gameplay approximation, not finite-element hull stress simulation.
- Dry-space fluid mesh masks now test cell faces and use pitch/roll as well as yaw. Mesh refreshes remain budgeted; this needs client visual confirmation and can conservatively remove boundary water cells.

Ship explosion damage (2026-11-11)
- TNT, TNT minecarts, and tank HE explosions trace bounded blast rays through assembled ship blocks. Material resistance attenuates each ray; stronger shells use their existing explosion power. Water does not completely shield mobile hulls; solid terrain still shields them.
- Ship hull materials are damageable independently of the HE terrain whitelist. Existing terrain restrictions remain intact.
- Damage is batched per ship: inventories are flushed, destroyed parts removed, component counts recalculated, and compartment/connectivity checks invalidated. Surviving inventories remain aboard; destroyed cargo is lost.
- Claims and unbreakable blocks are respected. Explosions configured not to affect blocks do not damage ship parts.
- Projectiles trace actual rotated component boxes, so HE hits hull surfaces instead of the ship's encompassing bounding box.
