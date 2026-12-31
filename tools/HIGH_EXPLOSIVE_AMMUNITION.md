# High explosive tank ammunition

Press J (rebindable) from an authorized gunner/commander seat to switch standard/HE. Switching is blocked during reload. Selection is saved per vehicle. Char B1 uses HE appropriate to its currently selected gun. Machine-gun-only L3/35 has no HE.

HE calibers: 20, 37, 40, 45, 47, 50, 57, 75, 85, 88 and 152 mm. Find rounds in the ammunition creative tab and load the vehicle inventory. The existing reload/Empty/loaded HUD reflects the selected ammunition.

Impact creates a non-incendiary explosion, increasing with caliber. Gameplay power = min(4.5, 0.65 + caliber/40); these are gameplay settings, not historical explosive-fill figures. Uses vanilla explosion exposure, mobGriefing and existing claim protection.

HE destruction is restricted by HEExplosionProtection and data/arms_and_armistice/tags/blocks/he_destructible.json to wood building materials, cobblestone variants, fences/gates, barbed wire, plants, glass/panes, plain/colored/glazed terracotta and light-source blocks (including unlit lamps/candles/campfires). Other blocks remain intact and shield entities. Entity damage remains enabled subject to claims. Other projectile/explosion types are unchanged.

Shell geometry and icons are temporary scaled 75 mm assets pending the user's HE model. No dedicated sound assets were added.

Validation: compileJava/processResources and all 11 HE model JSON/texture references checked. Live gameplay verification remains pending.
