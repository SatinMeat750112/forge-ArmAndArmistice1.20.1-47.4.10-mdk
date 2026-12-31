Created-ship helm menu
- Press the inventory key (E by default) while piloting a created ship.
- Save updates the ship name (48 characters) and owner-chosen class (32 characters).
- Only the mounted owner or operator may request/update helm data. The server validates packet lengths, permission and ship identity.
- Class counts are case-insensitive and persisted across chunk unloads/restarts; docking/destruction removes the ship. Ships from older saves join the index when first loaded after this update.
- Preview renders the actual assembled blocks, fitted and clipped inside the black panel.
- Ammo counts mod shell, HE and round stacks in captured cargo NBT. Mobile cargo remains the assembly snapshot until inventory interaction is implemented.
- Fuel, hull integrity and flooding show N/A rather than fabricated percentages; these simulation systems do not yet exist.
- Compilation verified; live UI testing is still needed after restarting the development client.
