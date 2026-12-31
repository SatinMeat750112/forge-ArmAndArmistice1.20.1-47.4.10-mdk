# Ship interactions and launch inspection � 2026-11-08

Scope selected by user: player interactions first; full redstone and automation simulation deferred.

## Controls and supported behaviors
- Climb ship-mounted ladders and other vanilla climbable-tag blocks using normal movement/jump/sneak. Moving ships carry climbing occupants as well as standing occupants.
- Right-click a storage block or workstation to open its native menu. Chests/barrels/shulker storage and furnace/brewing inventories are backed by their native block entities. Crafting, anvil, cartography, smithing, stonecutter, grindstone, loom and enchanting menus use ship-relative access and distance validation.
- Furnaces/smokers/blast furnaces and brewing stands execute native processing ticks with Minecraft recipes and fuel. Only those processing block types tick; there is no whole-ship block-entity ticking scan each frame.
- Wooden doors, hatches and fence gates toggle normally. Levers/buttons change their stored states, but do not constitute a working redstone circuit system. Shift-right-click retains placement. Existing ownership/operator and reach checks apply.
- Engine diesel inventory remains separate. Native inventory data is flushed before saving, docking, breaking or splitting the ship.
- Bed sleeping/respawn, sign editing, jukebox playback, and arbitrary mod-specific interaction protocols are not supported by the generic menu bridge yet; unsupported non-menu interactions show a message instead of touching unrelated terrain.

## Dry compartments
- Full dry collision cubes, closed doors and closed trapdoors seal compartments. Fences and partial blocks do not form full seals.
- Newly recognized cells after editing no longer copy ocean water into sealed lower decks. Initial water already inside a build and simulated floodwater still persist; closing a breach is not pumping.
- Above-water openings can connect lower decks to air without causing a submerged leak. Actual underwater ingress remains gradual.
- Server-authored dry cells are compressed into a bitset, synchronized only when changed, and initialized immediately on launch/reload. Occupant water immersion/eye checks and client underwater fog use that mask. Real ocean terrain is left intact; ocean surface mesh clipping is not implemented.

## Launch checks
- Opening/refreshing creation scans the connected structure and checks water reachability below the detected waterline. Creation repeats the check on the server.
- UI displays sealed status or a breach warning and disables Create when a check fails. Failed checks are also enforced server-side.
- Yellow line outlines show inferred water-entry gaps for two minutes after inspection, including after closing the screen. Refresh after repairs. Up to 2,048 outline cells are transmitted per result.
- Breach inference identifies interior cells with a floor and walls in at least three horizontal directions, then traces exterior-water paths. Highly unconventional/open hull shapes may need manual inspection; this is not a full naval geometry solver.
- Both compartment analysis and inspection cap their bounded grid at 1,048,576 cells, covering the existing 48-block extent limit and 20,000-block count limit. Inspections are explicit, not per-frame. Compartment rebuilds remain spread across ticks.

## Validation
Production-algorithm harness: sealed hull, side/floor/multiple breaches, above-water opening, existing water persistence, sealed-room edit, initial open-deck displacement, sinking and no-water gravity.
Forge GameTests: native chest persistence, moving crafting menu, furnace recipe processing, hatch state storage without terrain mutation, native climbing hook, and hull check. All three required Forge GameTests passed, including dry-occupant water physics and restoration of immersion after flooding. Log: C:/Users/Nicholas/Documents/Codex/2026-09-25/op-2/work/ship-gametest-verified.log.

References used alongside the locally mapped Minecraft source:
- https://docs.minecraftforge.net/en/1.20.1/blockentities/
- https://docs.minecraftforge.net/en/latest/gui/menus/
