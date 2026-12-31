# Panzer II C update — 2026-10-18

Imported the newest saved panzer2c.bbmodel, including its texture and forward/reverse animations. The commander_hatch locator is preserved in the source and excluded from renderable cube export. Geometry contains 2787 cubes / 115 authored bones plus the chassis root. The gun bone is now `gun`; the old `gun2` no longer exists. Gun pivot and muzzle were updated to the new geometry. Existing spawn-item artwork is preserved.

## Operation

Hold the use/right-mouse control to fire the KwK 30 automatically; tap for individual shots. Gunner and enabled commander controls use the shared server seat permissions. Each successful shot consumes the 20×138mmB ammunition (`arms_and_armistice:round_20x138mmb`), from the tank first and then the operator. Ten shots require a 156-tick / 7.8-second magazine-change pause. Empty ammunition or damaged gun/turret does not advance magazine state. Cadence alternates 4 and 5 ticks (1200/280 ticks per shot, quantized to Minecraft ticks). Magazine progress and cooldown survive save/load. There is no queued fire after release or leaving the seat.

Forward maximum changed from .32 to 40/72 = .555556 blocks/tick (about 74% faster). One block is treated as one metre; 20 ticks/sec makes this 40 km/h on level ground before terrain, turning and damage modifiers. Reverse speed stays .16 blocks/tick. Acceleration remains shared vehicle tuning.

## Sources and distinction between history/game data

- The Tank Museum, Panzer II: https://tankmuseum.org/tank-nuts/tank-collection/panzer-ii/ — historical vehicle reference, 40 km/h road speed.
- Gaijin vehicle profile: https://warthunder.com/en/news/2778-vehicle-profile-pzkpfw-ii-ausf-c-f-and-dak-en/ — KwK 30 and 10-round magazine.
- War Thunder vehicle data: https://wiki.warthunder.com/unit/germ_pzkpfw_II_ausf_C — 280 shots/minute.
- War Thunder older detailed data: https://old-wiki.warthunder.com/Pz.II_C — 7.8-second stock reload. This is a gameplay reference, not a claim of a fixed historical reload time.

## Audio source investigated

Gaijin Entertainment's official War Thunder FMOD project:
https://github.com/GaijinEntertainment/fmod_studio_warthunder_for_modders

Its README links https://live.warthunder.com/contribution_agreement/ . Section 2 grants use for content submitted to Gaijin / use in connection with War Thunder; no cross-game redistribution permission was established. Attribution alone is not a substitute for that permission. No Gaijin audio has been imported or represented as licensed. The MDK's existing firing and movement recordings remain in use. Separate permission would be needed before bundling these War Thunder assets here.

Additional official policy review requested by the user:
- https://legal.gaijin.net/contribution sections 2.1, 2.2 and 5.1.2: limited permission for Gaijin UGC and otherwise expressly authorized uses; no general third-party-game asset license found.
- https://legal.gaijin.net/en/termsofservice Appendix 2 (EULA), sections 3.2.1 and 4.1: restricts redistribution of game parts and identifies sounds as protected content.
- https://legal.gaijin.net/contentrules section 1.5 concerns permitted soundtrack use with War Thunder-related content; it is not a blanket sound-effect license for other games.
- https://legal.gaijin.net/press-kit-guidelines reviewed; no general game-audio redistribution grant found.

Validation: compileJava and processResources passed; asset hierarchy/animation references/source hash checks passed; extracted production cadence method passed 100 magazines / 1000 simulated shots. In-game rendering and operation still require a client restart and live check.

## 20×138mmB ammunition addition
Imported the authored inventory icon and cartridge model from Downloads/20×138mmb_round.bbmodel and 20×138mmb_model.bbmodel. Source copies are in tools/blockbench/ammo_20x138mmb. The item is in the Ammunition tab. Panzer II C consumes this item from tank cargo first, then the operator inventory; its ammo slots reject fire charges. Projectile definition uses the new mesh and texture while retaining existing ballistic gameplay values and 10-shot firing cycle. Projectile geometry is centred and scaled to 20% of the authored model for rendering.
