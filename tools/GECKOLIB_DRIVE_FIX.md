# GeckoLib 4.8.2 driving animation fix

Cause: the controller selected idle using DRIVE_SPEED, which was written only in server-side travel(). Minecraft 1.20.1 LivingEntity.travelRidden calls travel only when isControlledByLocalInstance(), which for a player rider means the local client. Therefore driving can occur without server travel updating DRIVE_SPEED.

The inherited GeckoLib controller now selects forward/reverse/idle from per-tick signed horizontal position changes projected onto hull heading. Both local motion and remote entity interpolation feed it. Teleports over two blocks per tick and initial positioning are excluded. This changes animation selection only, not vehicle movement authority or physics.

Compatibility inspected against installed GeckoLib 4.8.2 source: BakedAnimationsAdapter accepts timestamp objects with vector arrays; AnimationController supports the existing setAndContinue/RawAnimation.thenLoop calls. All four animation resources have nonzero lengths and matching geometry bone names. No claim of gameplay verification: no game or build launched, per user preference. Restart the development client to load Java changes; a resource reload alone cannot replace its controller code.
