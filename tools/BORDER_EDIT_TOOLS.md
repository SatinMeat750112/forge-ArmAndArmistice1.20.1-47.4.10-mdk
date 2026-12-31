# Border editing tools

Imported the embedded 16x16 sprites from Edit Staff.bbmodel and Eraser Tool.bbmodel.

Put a country/province/city/capital border item in the off-hand and an edit staff or eraser in the main hand.
- Hold right-click to paint or erase. The eraser removes only the off-hand border type.
- Sneak + right-click with the staff switches Paint / Line.
- In Line mode, right-click a start and an end. Left-click cancels the anchor or pending stroke.
- Staff targets all visible loaded terrain without vanilla reach restrictions. Eraser targets saved border markers at any world distance, including outside render range.
- Angled lines use four-connected grid steps; every new border column follows the top of solid terrain.
- Strokes retain the existing 8192-column construction limit and are processed in small batches. Chunk terrain between endpoints is sampled before placement.

Regular tools require leadership and edit only the leader's own faction. Get them from the faction territory tools button or Armistice Blocks creative tab.
Admin tools are granted through Admin > Faction Management > Admin border tools (on the faction list). They have a permanent enchantment glint, require operator permission at use time, and have no recipes or creative entries. Admin staff can extend another faction's ring; new disconnected rings use the selected faction, or remain unowned when none is selected.

Disconnected construction starts a separate layout; the previous active layout does not join distant blocks. Connected fragments of the same unclaimed ring can merge. Distinct claimed rings and owners cannot be joined. Legacy disconnected drafts are separated at /claim. Claim geometry and protection update only through /claim, as before.
