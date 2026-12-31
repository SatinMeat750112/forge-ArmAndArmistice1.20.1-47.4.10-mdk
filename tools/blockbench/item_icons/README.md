# Native Blockbench inventory icons

The installed PNGs are native Blockbench Advanced Screenshot renders of the current MDK geometry and textures. `native_icons_sheet.png` is the unmodified 2048px export. Individual icons are cropped into 512px cells and downsampled to 256px with transparent margins.

To refresh:
1. Run `python tools/render_model_item_icons.py` (requires NumPy). This creates a render-only generic `.bbmodel` sheet, preserving the source MDK assets. Bone and cube transforms are baked for the preview; it is not a replacement gameplay model.
2. Open `tools/blockbench/item_icons/render_sheet_front.bbmodel` in Blockbench.
3. View > Advanced Screenshot: South, 2048 x 2048, Zoom enabled at 20, Multisampling, Shading on, Edit Gizmos off. Keep the default camera target. Save the PNG as `native_icons_sheet.png` in this folder.
4. Run `python tools/blockbench/item_icons/split_icons.py` (requires Pillow). It checks transparent edges, writes the 13 item icons, and leaves the full native export intact.

The former Blender generator has been replaced by this Blockbench workflow. No AI-generated imagery is used.
