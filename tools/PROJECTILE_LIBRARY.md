# Projectile library: 75mm shell

Forge 1.20.1 / Java 17 / GeckoLib 4.8.2. Source package: `net.satinmeat750112.armsandarmistice.projectile`.

## Included assets

- `geo/shell_75mm.bbmodel`: original 75mm Blockbench projectile source.
- `geo/shell_75mm_item.bbmodel`: latest supplied Blockbench icon source.
- `geo/shell_75mm.geo.json`, `textures/entity/shell_75mm.png`: centered runtime projectile.
- `textures/item/shell_75mm.png`, `models/item/shell_75mm.json`: ammunition item.
- `tools/export_shell_75mm.py`: repeatable source export.

Export preserves the shell's authored shape/UVs and centers it on its flight origin. Forward is model -Z. The original `.bbmodel` files remain unmodified.

## Current use

The `arms_and_armistice:shell_75mm` item is in the Ammunition creative tab. The Sherman accepts it in its ammunition slots and consumes one per shot, tank inventory first and player inventory second. Fire Charges no longer fire the Sherman. Existing stored Fire Charges can still be removed. Other template tanks retain their previous ammunition until configured separately; their shared firing implementation now also uses the non-incendiary shell projectile.

The 75mm definition uses 25 damage, 1.65 blocks/tick, and a 400-tick maximum flight lifetime. The Sherman's existing 10-second reload and sight convergence are retained. Projectiles fly straight with zero spread/gravity, check blocks/entities along each movement segment, exclude the firing vehicle and its occupants, and despawn on impact. They do not ignite entities, place fire, explode, or place red-concrete markers. Existing fire on a target is not extinguished.

## Add another round

1. Register its ammunition Item and creative-tab entry.
2. Add a centered GeckoLib geometry, texture, and animation JSON (empty animations are supported).
3. Register a `ProjectileDefinition` with a unique ResourceLocation on both client and server during setup. Pass an item supplier, damage, speed, lifetime, and the three resource paths.
4. Consume that ammunition in the weapon's server-side firing method, then call:

```java
ProjectileLibrary.launch(level, owner, definition, muzzle, direction);
```

All definitions share the registered `library_projectile` EntityType and renderer. The definition ID is synchronized and stored in NBT, along with age and the standard projectile owner/motion data. The renderer selects model/texture from the definition and aligns it with the launch direction. Unknown saved definitions fall back to the 75mm definition.

Use `ProjectileLibrary.registerImpactHandler((shell, hit) -> ...)` during common setup for specialized damage. Return true if damage has been handled, false to use the normal thrown-projectile damage. The projectile despawns either way. The MDK installs a tank-component damage handler in common setup; tank damage is applied once, without also subtracting a second direct-health hit. The generic flight code has no dependency on tank classes. Forge ProjectileImpactEvent is also respected.

## Reuse in another project

Copy the projectile package, assets, and exporter. Adapt the namespace and the `Moditems` / `ModEntities` references in `ProjectileLibrary`; register the entity type and client renderer as shown in the MDK integration files. Include Forge and GeckoLib at compatible versions. Keep the item supplier deferred to avoid registry initialization cycles. This is a reusable source library, not a standalone published dependency.

No build or gameplay tests were run, at the user's request.
