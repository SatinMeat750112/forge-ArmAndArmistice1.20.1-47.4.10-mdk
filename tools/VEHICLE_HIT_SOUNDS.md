# Vehicle impact sounds

Metal Impact Sounds by Brian MacIntosh (BMacZero), CC0 1.0.
Source: https://opengameart.org/content/metal-impact-sounds
License: https://creativecommons.org/publicdomain/zero/1.0/
Downloaded October 9, 2026: bing1.wav, bong1.wav, clink1_0.wav, thud2.wav, thud3.wav.
Original URL prefix: https://opengameart.org/sites/default/files/

Converted to mono Ogg Vorbis, trimmed quiet leading/trailing samples, peak normalized to -3 dB, with a short tail fade. These are freely licensed metal impact effects, not authenticated ballistic test recordings. No synthesized replacement audio.

All vehicles registered with ArmorSystem receive positional sounds for library ammunition, including stopped/penetrating hits and ricochets. Vanilla and other Forge projectile impact events use light impact audio. Near misses do not play an impact. Shell-class library projectiles currently use damage >=12 to select heavy audio. Future profiles reuse this behavior. The server sends each impact to nearby players; shotgun pellets landing on the same vehicle in one tick share one sound. Unrelated melee/environment damage is unchanged.

No build or gameplay tests run per user preference; resource references and Ogg format reviewed statically.
