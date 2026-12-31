Performance pass — 2026-11-02
Latest log: no Can't keep up / ticks-behind warnings. One ConcurrentModificationException during asynchronous chunk storage; source not established or fixed here. Logs contain no frame-time profile.
Changes:
- Exact center/extent yaw projection replaces eight-corner object allocation in ship navigation and bounds updates.
- Straight-line ship motion translates the cached bounds rather than rebuilding every component bound.
- Ship preview caches the local bounds until parts change.
- Editing raycasts are reused within a player tick only while eye/look, targeted ship pose and parts identity are unchanged.
- Drive packets send immediately on input/ship changes, otherwise every five client ticks. The existing ten-server-tick timeout remains.
Validation: 200,000 comparisons of new bounds against corner projection, covering rotated boxes and large world positions. Compilation verified separately in ship-performance2-build.log. No measured in-game FPS or tick-time improvement claimed.
