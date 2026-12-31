# Kar98k

Both variants derive from tools/blockbench/kar98k/Kar98k_with_scope.bbmodel.
The scopeless geometry excludes only the scope subtree. Original texture and bolt cycle retained.
Separate GeckoLib animation resources contain holding, firing/cycling, empty/tactical reload, draw and stow.
Five rounds total, 7.92x57mm ammunition, server-owned action state, existing headshot/armor systems.
Empty scopeless reload fills from a clip; scoped and partial reloads insert individual rounds.
Left mouse aims; right mouse fires; R reloads; H stows. Scoped ADS has 4x FOV magnification.
Both rifles and ammunition are in Small Arms and Equipment. No recipe is imposed.

Historical reference: National Army Museum, Mauser KAR98 7.92 mm bolt action rifle, 1940:
https://collection.nam.ac.uk/detail.php?acc=1996-07-97-1
Damage, timing, penetration and zoom are gameplay tuning values.

Reload revision: reimported resaved scoped source, including bullets and scope_crosshairs bones.
Clip remains seated while bullets strip down independently; empty clip clears during bolt closure.
Right hand operates bolt/loading; left hand stays under fore-end. Source bolt travel retained with full unlocking and locking phases.
Operation reference: U.S. War Department, Military Intelligence Service, Special Series No. 14 (1943), section II.3:
https://www.lonesentry.com/manuals/german-infantry-weapons/kar98-german-rifle.html
