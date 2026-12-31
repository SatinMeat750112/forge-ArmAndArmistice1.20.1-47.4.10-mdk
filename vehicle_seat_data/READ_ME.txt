VEHICLE SEAT DATA

Dedicated folder for vehicle seat positions and seat marker exports.
Each seat is labeled driver or passenger with its seat index.

The initial JSON files are reference snapshots of current road-vehicle Java constants.
They are not runtime configuration: editing them alone does not change seats in-game.
The source field in each file identifies the current implementation.
Tank, artillery, and ship seating are not included in these initial snapshots.

Coordinates use model units: 16 units = 1 Minecraft block.
Local game coordinates are (X / 16, Y / 16, -Z / 16), then rotated with the vehicle.
The rider-specific riding offset is also applied to Y.
