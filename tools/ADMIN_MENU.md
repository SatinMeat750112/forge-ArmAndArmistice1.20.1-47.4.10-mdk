# Admin menu

Run /adminmenu in game with operator permission level 2 (or single-player cheats enabled). The server validates permission and sends a clientbound-only packet opening the menu. No keybind is added.

The launcher reuses the vanilla gamemode-switcher panel and slot sprites with six selectable icons. Click, arrow keys, or Tab select a category; Enter opens it. Each requested category has a titled placeholder page with Back/Escape returning to the launcher. Escape from the launcher closes it. Screens do not pause the world.

No management actions or data are implemented yet. Future action packets must enforce server-side permissions independently. Rebuild/relaunch the development client for Java changes. Source/API checks only; no build or gameplay tests run.
