# Admin Faction Management
Open /adminmenu > Faction Management. All reads and changes require server operator permission level 2; no non-operator menu or permissions are added.

Create and rename factions using display names; internal scoreboard IDs remain stable so memberships, leaders, alliances, whitelists and cities survive renames. Existing scoreboard teams appear automatically. Delete requires confirmation and removes team membership, leader metadata and all faction metadata, including reciprocal alliance references. It does not delete city buildings or player inventories.

Each faction has paginated Members, Alliances, Whitelist and Cities tabs with add/remove controls. Members and whitelist entries accept player names or known UUIDs. Member changes reuse the scoreboard membership used by Player Management; moving a former leader out clears that faction's leader record. Whitelist entries persist UUID/name metadata for later membership flows; they do not change the server login whitelist or automatically join players. Alliances are mutual metadata, without new combat/diplomacy rules. Cities store name, dimension and the adding admin's current block coordinates; no land claims or protection rules are added.

The world saves metadata as aa_factions alongside the existing aa_player_admin leader data. Player Management shows faction display names. Network requests identify factions by stable IDs and verify permissions server-side. Disk persistence and services are separate from the screen for future work, but access remains admin-only.

Source and mapped API checks performed; no Gradle build or gameplay tests run.
