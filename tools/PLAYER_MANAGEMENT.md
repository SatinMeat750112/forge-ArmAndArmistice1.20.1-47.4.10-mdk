# Player Management
/adminmenu -> Player Management. All snapshots and mutations require server permission level 2. The searchable paginated list includes online players, offline playerdata UUIDs, and currently loaded named entities. Unknown offline names fall back to UUID. Player details include inventory/equipment/cursor/ender chest (read-only), health, food, XP level, dimension/position, deaths, player/mob kills and play time. Inventory snapshots refresh while the detail screen is open.

Actions: ban/unban (vanilla player ban list), kick, freeze/unfreeze, assign faction leader, remove faction membership, clear inventory/equipment/cursor/ender items. Destructive controls have confirmation screens and optional kick/ban reasons. Offline inventory clearing backs up the original playerdata file. Freeze is persisted and applies on login; frozen players cannot move, attack, interact or break blocks. Frozen named entities are held in place and cannot deal attack damage.

Faction membership currently uses vanilla scoreboard teams because no faction subsystem existed. Create a faction using `/team add <name>`, then choose it using the Faction button. Assigning a leader joins the target to that team, replaces its leader, and saves leader UUID metadata. Removing a member also removes their leader entries. A later Faction Management screen can reuse this data.

Name an entity with a name tag to test through the same list. Entities have [Entity] labels. Inventory viewing/clearing supports living equipment, Container and InventoryCarrier contents, and dropped item entities. Other custom entity inventories are not exposed automatically. Entity kick discards the selected entity; entity ban discards it and blocks that UUID from loading again. A newly spawned entity with the same name has a different UUID and is not banned. Unloaded unnamed entities are not in the list; entity records are not a player account substitute. Entity player-only stats do not apply.

No real players or entities were modified during installation. Source/API verification only; no gameplay tests run.

The Banned Players toggle searches the vanilla ban list, including accounts without playerdata in this world. Select a banned player and click Unban, then confirm. Show All returns to the full roster.
