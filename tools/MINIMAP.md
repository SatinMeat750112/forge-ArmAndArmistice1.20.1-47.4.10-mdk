# Terrain minimap

The small top-right HUD retains the Blockbench frame; coordinates are plain X, Y, Z numbers below it. M opens the expanded map and HUD settings. Scroll over the expanded screen to zoom between 128 and 1024 blocks across; the default is 256 blocks for local detail. North stays up and the player arrow follows heading.

The client samples loaded surface terrain in 16-row batches (one full refresh every eight ticks). Distant terrain uses the saved vanilla scale-3 exploration map; unmapped terrain is dark. This is a surface map, including dimension roofs, not a cave map. It does not provide street routing or JourneyMap integration.

Right-click the expanded map to create a named waypoint. Right-click near an existing waypoint to rename or delete it. Markers are private to the client and saved per world/server and dimension in config/arms_and_armistice-waypoints.json. They show as yellow markers in the HUD and named markers on the larger map.

Permission-level-2 operators automatically reveal their current 1024-block vanilla map tile. Reveal starts near the tile center and progresses outward, with only one asynchronous chunk request per server at a time. Previously sampled pixels are reused. This loads/generates unexplored chunks, so initial completion can take several minutes and increases saved terrain. It does not map an entire infinite world. Clients cannot request or grant operator reveal. Revealed terrain remains in the player's saved map after demotion.

Reference: https://teamjm.github.io/journeymap-docs/latest/client/basic-usage/
Source/API checks only; no gameplay testing or Gradle build performed.

## Terrain history and navigation
Explored terrain is cached per world/server, account, and dimension under `arms_and_armistice/maps/` in the game directory. Compressed region files survive reconnects and client restarts. Nearby loaded chunks are resampled continuously, so revisiting updates changed buildings and terrain. Sampling runs even while the expanded map is looking elsewhere. Coarse vanilla exploration/operator reveal also enters the cache, with detailed local samples taking priority.

Left-drag the expanded map to browse saved regions. Right-click still creates or edits a waypoint at the displayed world location. Recenter resumes following the player; closing the map restores HUD following. Unvisited regions remain dark. Disk reads/writes run on one background worker; the in-memory region cache is bounded. Autosave runs every 10 seconds and flushes on dimension changes/disconnects. Abrupt process termination can lose the most recent unsaved samples.
