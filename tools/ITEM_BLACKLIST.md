# Item blacklist

/adminmenu > Items Manager: search by translated item name or registry ID, select Add or Remove, and toggle between all items and the blacklist. Lists are paginated. Each change is acknowledged with an authoritative snapshot; all connected clients receive updates. No blacklist entries are preselected.

Only server permission level 2+ may change the list. The list persists in the overworld SavedData file aa_item_blacklist.dat, shared across dimensions. Non-operators have matching inventory/armor/offhand and carried cursor stacks removed each server tick and on login. Operators may retain items. Ground item spawns are canceled for everyone; existing drops are removed immediately on a change and checked on item ticks. Living drops are filtered before spawning.

RecipeManager lookups reject matching assembled outputs, including cached furnace recipes and recipe lists used by smithing/stonecutting. Applies to operators too. Already displayed result slots are invalidated on changes and blocked on click. Removing a blacklist entry restores future acquisition/crafting; previously deleted items are not restored. Third-party crafting systems that bypass vanilla RecipeManager may require their own integration.

Checks: local Forge/Minecraft API source review and resource/mixin wiring review. No builds or gameplay tests were run, per user preference. Restart the client/server after rebuilding to activate Java/mixin changes.
