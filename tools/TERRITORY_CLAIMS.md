# Claims, map labels and nearby protection

Ring geometry is validated only when /claim is run. Border placement/removal records edits without flood-filling or changing the last finalized protection area. Hold the matching border type and stand inside the old or new territory, then /claim to apply the edit. A ring with no enclosed land resets when /claim runs. Cities/capitals remain independent of damaged country borders. Faction deletion still clears ownership.

Use /claim on a closed city ring first, then /set city [name] to define its map location or rename it. Cities can also be renamed through the faction menu. All city markers use the imported Blockbench city/capital/town icons. Faction names appear separately near the area-weighted center of the outer claimed territory, constrained to a claimed column. Full city names wrap within the map rather than being truncated or prefixed with the faction name.

Protection is active only within an 8-chunk radius in X/Z around any player in the same dimension. Outside this 17x17-chunk neighborhood, claims remain saved but protection is inactive. Nearby claim lookup caches are discarded as players move away; no chunk loads are triggered. Border-block ownership restrictions still apply globally.

Border outlines/icons remain visible only while holding a border tool. Network updates are batched to once per second and omit protection masks. World border rendering caches nearby markers within 64 blocks, limits outlines to the nearest 512 and detailed icons to 96. Minimap borders use a cached texture. Faction/city label snapshots are shared between players per dimension and refresh within five seconds.

Admin transfer remains available in Territory > Transfer and /claimtransfer <faction>. Existing nesting, whitelist and one-capital limits remain in place. Outside nearby active chunks, automated damage and other changes are not blocked by territory protection.
