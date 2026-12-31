# Projectile inspection mode

Operators: `/projectiledebug on` enables server-wide inspection; `/projectiledebug off` disables it; `/projectiledebug` shows status.

New mod projectiles spawn exactly five blocks from the muzzle along their launch direction and freeze immediately. They retain their real mesh and flight orientation, receive full block light and a glowing outline, and have extended render distance. Frozen ticks skip collision, gravity, damage and lifetime expiry. Ammo is consumed normally. Switching off releases them with their original velocity; normal ballistics and impacts resume. Existing flying shots and vanilla projectiles are unaffected. The toggle resets on server restart; saved frozen shots resume when loaded while debug is off. Use a clear firing lane for an unobstructed view of the mesh.

Projectile launch orientation now uses the same rotateTowardsMovement convention as flight updates, with previous/current angles initialized together before spawning. This also fixes debug-frozen shots, which never reach a flight tick. Zero-gravity projectiles now update orientation through the same path.
