# Winter weather

Winter converts precipitation to snow in precipitation-enabled skylit biomes outside the winter_snow_excluded biome tag. Deep ocean variants, warm ocean, desert, savanna variants and mesa/badlands variants retain vanilla precipitation. Dry dimensions stay dry. Rain/thunder controls still start weather; Winter determines its local form. No clear-weather snowfall is forced.

Client precipitation rendering, rain splash/sound checks, server rain checks and natural snow-layer placement honor the season. Vanilla block light/placement constraints remain. Existing natural snowy biomes remain snowy normally. Seasons do not automatically remove placed snow or alter water freezing. Snow layers persist outside winter under vanilla snow rules.

Winter fog applies outdoors in eligible snowy regions, with a cool tint and terrain visibility capped at 112 blocks in clear weather, blending to 64 in storms. Underwater/lava, blindness/darkness and indoor fog are untouched. All players receive the season on login and whenever an operator changes it, independent of admin-menu visibility. World season persists across restarts.

Static API/mixin checks only; no builds/gameplay tests run. Restart/rebuild client and server for changes.
