# Dedicated ship fuel storage

Engine-powered ships require at least one Ship Fuel Storage block at creation. U-boats additionally require ballast and a wall or floor hatch. Both hatch styles can be operated on moving ships; wall halves open/close together and collision/sealing follows state.

Fuel storage uses the latest saved Blockbench image asset. Right-click with an existing or metal diesel can to transfer its remaining diesel; the empty can is returned when emptied. Partial transfers leave the remainder in the can. Empty-hand use reports storage level. No inventory screen opens. Each storage block holds 675 fuel units (27 full cans), and each unit supplies 200 moving ticks. All storage on the craft contributes to helm capacity and fuel percentage; normal chests do not.

The old engine inventory cannot be opened or refilled. Existing engine fuel is retained in saved data and migrated into storage when available, without overflowing capacity. Untransferred fuel remains saved for later migration. Legacy empty cans remain recoverable by breaking their engine. The migration scan stops once legacy fuel is exhausted and rechecks after edits.

Adding/removing storage updates capacity. A mined storage block retains its fuel as item block-entity data. No general item-handler capability is provided, so vehicles and ordinary inventories do not treat it as a fuel source.
