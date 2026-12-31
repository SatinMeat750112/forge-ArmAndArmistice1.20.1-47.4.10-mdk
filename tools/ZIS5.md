# ZIS-5 transport integration

Imported the latest saved `ZIS-5.bbmodel` (October 17, 2026), preserved under `tools/blockbench/zis5/`. Re-export with `tools/export_zis5.py`.

The export keeps all 2,360 cubes and the original texture. Geometry is recentered by subtracting `(1.25, -0.08072, 39.275)` model units; authored seat locators use precisely the same transform. Driver and front passenger come first, then eight rear bench positions. The two front locator roles are swapped per the in-game correction: driver uses source passenger9, and passenger 1 uses source driver. The existing four Kübelwagen seats retain their previous positions.

Forward/reverse wheel rotation retains the authored direction. Rear axle keyframes are completed from zero to a full revolution; the reverse front-wheel loop is completed to 360 degrees. Front-wheel spin is assigned to each wheel rather than their shared parent so wheel steering has a stable upright axis.

## Gameplay

- Ground Vehicles creative tab: ZIS-5 placement item rendered from the imported model.
- Right-click to board; Shift to dismount; WASD drives forward/reverse.
- X toggles the engine, G cycles ten seats, C toggles cruise, K toggles the canopy. Existing key bindings are reused and remain rebindable.
- Sneak-click the unoccupied truck for cargo/fuel. Inventory is locked while anyone is aboard.
- Sneak-click while holding a ZIS-5 item to pack the unoccupied vehicle. Cargo, fuel, health and canopy state persist.
- 26 cargo slots plus the existing fuel slot; existing engine audio, fuel HUD and impact sounds.
- Shared server-authoritative wheeled chassis, oriented component collision, projectile hit checks and territory protection. No weapon or forced tank camera.
- Gameplay tuning: 80 hull health, .42 blocks/tick forward, .16 reverse, .0045 acceleration, 1.5 degree steering coefficient; 20 blocks per fuel percent. These are game balance values, not claimed historical specifications.
- Unarmored profile; registered for long-range vehicle visibility.

The model has no separate spare group, so it does not receive a Kübelwagen-specific spare item. Canopy visibility is saved and synchronized independently.

## Validation

Checked source equality, exported cube count, bone/animation references, complete wheel loops, all ten locator coordinates, grounded wheel bounds, and clearance above the open cargo bed. Compile/resource processing is checked separately. Live driving/seat alignment has not yet been verified in Minecraft.

Seat-height adjustment: all ten seat Y values lowered by 4 model units total (0.25 blocks), retaining the corrected front-seat roles and original X/Z values.

Truck-bed standing: floor collision matches the authored deck height. Wheeled-vehicle collision discovery expands by 8 blocks to include long vehicle bodies across entity-section boundaries; physical contact still uses oriented component boxes. Regression checks cover landing, standing, walking, jumping, and the old section-boundary lookup miss.

Invisible-envelope correction: Level's inherited getEntityCollisions now uses oriented component overlap for wheeled vehicles, including support, placement and server anti-clipping queries. The broad-phase envelope is no longer returned as a solid shape. Normal entity shapes retain vanilla behavior. Verified open-bed clearance and solid floor/side panels at 24 angles (504 solver checks total).
