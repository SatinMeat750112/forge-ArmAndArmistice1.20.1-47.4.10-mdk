# U-boat battery power

Imported the saved six-element `Uboat Battery.bbmodel` at its original scale with its embedded texture. The battery is a ship equipment block with saved charge; no general inventory or external charging capability is exposed.

U-boats use diesel at the surface and battery energy once the entire craft is below water (five probes across the top of the craft bounds). Regular boats remain diesel powered and cannot charge or use batteries. Actual powered movement consumes energy once per tick, including combined horizontal/vertical movement. Idle, blocked movement, passive sinking and buoyancy do not charge batteries.

Each battery adds 12,000 movement ticks of capacity (10 minutes at 20 TPS). New batteries start empty. One operating engine charges four energy per moving surface tick; extra engines increase charging rate. Adding batteries increases endurance, not top speed. Empty underwater batteries stop powered propulsion; diesel is never used as an underwater fallback. Buoyancy/flooding physics remain active. Charge survives save/load, docking and mined-item drops.

Helm and HUD show charge and current power source. The battery bank caches membership until edits and uses charge/discharge cursors; surface detection is constant cost rather than a full hull scan.
