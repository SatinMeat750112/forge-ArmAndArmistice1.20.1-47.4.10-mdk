# Kübelwagen canopy and spare tire

Source: latest saved Kubelwagen.bbmodel, imported October 18, 2026.

K toggles the canopy for the driver (rebindable in Controls). An unoccupied vehicle also has a Toggle canopy button in its cargo menu. State is saved on the vehicle and in packed vehicle items and synchronized to observers.

New vehicles receive one Kübelwagen Spare Tire in cargo slot 1. The spare group is shown while any cargo slot contains this item. Removing it hides the mounted spare; replacing it restores it. The item uses the authored spare group and texture and is available in Ground Vehicles.

Old saved vehicles receive one spare on first load if cargo has space. No cargo is overwritten. Once migrated, removed spares stay removed across reloads and packing.

Validation: Java compilation and resource processing; source hash, required bones and animation bone references checked. Live client behavior still needs an in-game check.
