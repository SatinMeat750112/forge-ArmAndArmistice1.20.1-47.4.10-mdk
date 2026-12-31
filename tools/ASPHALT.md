# Aging asphalt

All asphalt variants are in Armistice Blocks: plain, white-line and yellow-line blocks, slabs and stairs; four aging stages; unwaxed and waxed forms (72 block items).

Unwaxed blocks advance one stage after 48,000 game ticks (two Minecraft days, about 40 minutes at 20 TPS). The fourth stage is final. Scheduled ticks persist across saves; unloaded chunks process due changes when ticking resumes. This uses elapsed game ticks, not the sun position, so sleeping or setting daytime does not instantly age a road. Timing is the STAGE_TICKS constant in AsphaltAging.java.

Honeycomb waxes a placed block and stops aging. Axes first remove wax, then scrape an unwaxed block back one stage. Waxed items can also be crafted from the corresponding block plus honeycomb. Slabs and stairs have normal crafting and stonecutting recipes from the matching full block. Slabs merge into doubles and both slabs and stairs support waterlogging. Aging and tool actions preserve facing, slab type, stair half/shape and waterlogging. Mine with a pickaxe; double slabs drop two items.

The most recent saved Blockbench export for each supplied variant is included in tools/asphalt_sources. The 34 supplied models are imported with their embedded textures. Full blocks authored at negative Z are centered into their block cell. Two gaps are derived from matching full-block geometry/textures: fresh white-line slab and stage-2 yellow-line stairs. Inner/outer stairs and top/double slab models complete vanilla placement behavior.

Run tools/export_asphalt.py to regenerate assets, blockstates, loot, recipes and tags from the saved sources. Existing language entries and tag values are preserved.

Static JSON/model/texture references and geometry bounds checked. No builds or gameplay tests were run, as requested.
