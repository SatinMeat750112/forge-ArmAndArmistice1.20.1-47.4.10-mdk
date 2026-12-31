# Ship construction assets

Imported the November 12 Blockbench saves: armor_frame_light_craft, armor_frame_tier_one, armor_frame_tier_two, armor_frame_tier_three, metal_scaffold, Hatch, and floor_hatch. The first five are texture projects; the hatches use their exported element geometry and authored bones.

Right-click an armor frame with any vanilla or modded block to apply its surface. For hatches, aim at the actual frame, door, or wheel bone and right-click with the material block. Each visible bone stores its own material. Empty-hand use opens/closes hatches. No selection toggle or hover text. Survival consumes one material block per changed surface. Material IDs are saved to block entities and synced aboard ships. Material changes are cosmetic: they do not confer the source block's function or armor. Modded models with no ordinary quads fall back to their particle texture.

New ships and placements accept armor frames and functional blocks (machinery, inventories, crafting stations, ladders, controls, lights and similar usable blocks). Ordinary structural building blocks must be applied to frames instead. Existing ships are not destructively converted. Datapacks can extend arms_and_armistice:ship_functional_blocks. Wall hatches occupy two placement cells; both halves are removed together on ship damage.

Initial game-balance frame values (RHA-equivalent mm / mass units): light craft 10 / 1; tier one 30 / 2; tier two 60 / 4; tier three 100 / 6. Hatches use 15 mm / 2 per occupied cell. Penetration uses existing projectile range falloff and impact angle. HE uses the frame material's blast resistance. These are gameplay values, not claims of historical accuracy.

Ship mass is cached after geometry edits. More mass reduces maximum speed and increases required air displacement. Engines contribute propulsion; flooding further reduces speed. Speed is clamped to 0.025–0.3 blocks/tick. Weight and maximum speed are shown on the ship HUD. Hidden opaque armor frames are culled from ship rendering.

Closed hatches seal compartments. Open hatches allow water entry according to the existing waterline/compartment logic. Metal scaffolds are fixed, climbable supports and do not seal air or accept cosmetic materials.

Server behavior is covered by Forge game tests; the new textured hatch appearance still needs a visual in-game check.

## Placement, crafting, and hatch animation correction
Held armor frames now place normally against armor frames, on terrain and moving ships, rather than applying another frame as a skin. Other material blocks still support direct customization. Combine one customizable frame or hatch and one non-frame material block anywhere in a crafting grid to pre-texture it. The result keeps its tier and existing item metadata and stores the whole-surface material; the recipe rejects extra ingredients and scaffolds.

Hatches use a local eight-tick opening/closing transition with seventeen poses from the authored hinges. No repeated server ship-data updates are used for animation. Custom material UVs span the full material tile on each hatch quad. Textured crafting results render their material in the item preview. Direct bone customization remains available; no toggles or hover descriptions were added.
