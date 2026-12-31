# Vehicle and chunk-loading optimization — 2026-11-09

Changes:
- Panzer IV / Churchill element collision boxes reuse the existing pose-cache result instead of allocating another converted box list for every query.
- Kubelwagen / ZIS collision boxes are cached by position and yaw. Movement or rotation invalidates the cache; component dimensions remain unchanged.
- Shared tank ammunition status caches the inventory search. Inventory change notifications and ammunition selection invalidate it. Reload counters still update each tick.
- Minimap sampling runs every 10 ticks instead of 5, staggered by player ID. Map identity packets are sent on map/dimension changes rather than every sampling pass.
- The minimap’s vanilla sampling call uses already-loaded chunks only. Missing chunks produce an empty sample instead of a synchronous load/generation request. This is scoped to the minimap; ordinary map items retain vanilla behavior.
- Operator auto-reveal remains enabled with one outstanding request per server and at most one generated chunk per second. It skips background generation while the requesting operator moves or average server tick time exceeds 35 ms. Already-loaded terrain can still be sampled. Distant automatic fill therefore progresses more slowly to prioritize gameplay.

Compilation and all six required Forge GameTests passed. Validation is recorded in work/vehicle-performance-final.log: isolated Forge GameTests for pose reuse/invalidation, ammunition insertion/removal invalidation, and loaded-only sampling, plus the existing ship regressions. The game client must restart to load changes. No before/after FPS or tick-time improvement has been measured yet. No JAR requested or produced.

Also fixed a dedicated-server class-loading issue in ShipDeckTransport by isolating LocalPlayer access in a client-only helper. The isolated test server exposed this during ordinary entity collision checks.
