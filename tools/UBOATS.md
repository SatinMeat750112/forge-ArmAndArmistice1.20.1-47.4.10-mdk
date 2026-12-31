# U-boats

Choose Regular boat or U-boat in ship creation. Class and name remain owner-defined.
U-boats require all normal ship components plus at least one ballast tank. Existing saves default to regular boats.

At the U-boat helm: E descends, Q rises, R opens the helm menu. W/S and A/D remain propulsion/steering. E/Q do not open inventory/drop items while piloting; screens and freecam retain their own input. Regular boats still use E for their helm menu.

Ballast can hold submerged depth with sufficient compartment air. Commanded movement needs the normal ship components and diesel; heavy flooding can overpower ballast and prevent ascent. Terrain collision and loaded-chunk checks still apply.

Breaking a ballast tank while its position is underwater creates a persisted inlet in that compartment. Replacing it stops that inlet but does not remove existing water. Sealed neighboring compartments remain separate. Open exterior hatches flood naturally when their water-entry path is submerged; closed hatches seal it. Geometry checks run on edits; water simulation retains its bounded rebuilding and once-per-second sampling.

Asset: latest saved `ballast tank.bbmodel`, an image-format Blockbench project with one 16x16 texture, imported as a full block. Available in the construction blocks creative tab.
