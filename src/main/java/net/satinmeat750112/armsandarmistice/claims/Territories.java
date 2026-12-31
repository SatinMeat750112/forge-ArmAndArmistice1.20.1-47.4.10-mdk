package net.satinmeat750112.armsandarmistice.claims;
import java.util.*;
import net.minecraft.nbt.*;
import net.minecraft.core.BlockPos;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.network.chat.Component;
import net.satinmeat750112.armsandarmistice.admin.*;
public final class Territories extends SavedData {
    public enum Kind { COUNTRY, PROVINCE, CITY, CAPITAL }
    public static final class Claim {
        public String id,faction,dimension,name;public Kind kind;public BlockPos first,second;public boolean enabled=true;public BitSet cells;public long[] markers=new long[0];
        public int minX(){return Math.min(first.getX(),second.getX());}public int maxX(){return Math.max(first.getX(),second.getX());}
        public int minZ(){return Math.min(first.getZ(),second.getZ());}public int maxZ(){return Math.max(first.getZ(),second.getZ());}
        private BlockPos cachedCenter;private BitSet centerCells;
        public BlockPos mapCenter(){if(cachedCenter!=null&&centerCells==cells)return cachedCenter;centerCells=cells;if(cells==null)return cachedCenter=new BlockPos((minX()+maxX())/2,0,(minZ()+maxZ())/2);long sx=0,sz=0;int n=0;for(int i=cells.nextSetBit(0);i>=0;i=cells.nextSetBit(i+1)){sx+=minX()+i%width();sz+=minZ()+i/width();n++;}if(n==0)return cachedCenter=first;double cx=sx/(double)n,cz=sz/(double)n,best=Double.MAX_VALUE;BlockPos chosen=first;for(int i=cells.nextSetBit(0);i>=0;i=cells.nextSetBit(i+1)){int x=minX()+i%width(),z=minZ()+i/width();double d=(x-cx)*(x-cx)+(z-cz)*(z-cz);if(d<best){best=d;chosen=new BlockPos(x,0,z);}}return cachedCenter=chosen;}
        public int width(){return maxX()-minX()+1;}
        public long area(){return cells==null?(long)width()*(maxZ()-minZ()+1):cells.cardinality();}
        public boolean contains(BlockPos p){return contains(p.getX(),p.getZ());}
        public boolean contains(int x,int z){return x>=minX()&&x<=maxX()&&z>=minZ()&&z<=maxZ()&&(cells==null||cells.get((z-minZ())*width()+x-minX()));}
        private boolean intersectsBox(Claim o){return dimension.equals(o.dimension)&&minX()<=o.maxX()&&maxX()>=o.minX()&&minZ()<=o.maxZ()&&maxZ()>=o.minZ();}
        public boolean contains(Claim o){if(!dimension.equals(o.dimension)||o.minX()<minX()||o.maxX()>maxX()||o.minZ()<minZ()||o.maxZ()>maxZ())return false;if(cells==null)return true;
            if(o.cells!=null){for(int i=o.cells.nextSetBit(0);i>=0;i=o.cells.nextSetBit(i+1))if(!contains(o.minX()+i%o.width(),o.minZ()+i/o.width()))return false;}
            else for(int z=o.minZ();z<=o.maxZ();z++)for(int x=o.minX();x<=o.maxX();x++)if(!contains(x,z))return false;return true;
        }
        public boolean overlaps(Claim o){if(!intersectsBox(o))return false;for(int z=Math.max(minZ(),o.minZ());z<=Math.min(maxZ(),o.maxZ());z++)for(int x=Math.max(minX(),o.minX());x<=Math.min(maxX(),o.maxX());x++)if(contains(x,z)&&o.contains(x,z))return true;return false;}
        public CompoundTag save(){return save(true);}
        public CompoundTag save(boolean includeCells){var t=new CompoundTag();t.putString("Id",id);t.putString("Faction",faction);t.putString("Dimension",dimension);t.putString("Name",name);t.putString("Kind",kind.name());t.putLong("First",first.asLong());t.putLong("Second",second.asLong());t.putBoolean("Enabled",enabled);t.putLongArray("Markers",markers);if(includeCells&&cells!=null)t.putLongArray("Cells",cells.toLongArray());return t;}
        public static Claim load(CompoundTag t){var c=new Claim();c.id=t.getString("Id");c.faction=t.getString("Faction");c.dimension=t.getString("Dimension");c.name=t.getString("Name");c.kind=Kind.valueOf(t.getString("Kind"));c.first=BlockPos.of(t.getLong("First"));c.second=BlockPos.of(t.getLong("Second"));c.enabled=t.getBoolean("Enabled");c.markers=t.contains("Markers")?t.getLongArray("Markers"):new long[]{c.first.asLong(),c.second.asLong()};if(t.contains("Cells"))c.cells=BitSet.valueOf(t.getLongArray("Cells"));return c;}
    }
    /** Placed but unclaimed borders, including edits pending /claim. */
    public static final class Layout {
        public String id=UUID.randomUUID().toString(),faction="",creator="",dimension="",replaces="";public Kind kind;public final Set<Long> markers=new LinkedHashSet<>();
        public CompoundTag save(){var t=new CompoundTag();t.putString("Id",id);t.putString("Faction",faction);t.putString("Creator",creator);t.putString("Dimension",dimension);t.putString("Replaces",replaces);t.putString("Kind",kind.name());t.putLongArray("Markers",markers.stream().mapToLong(Long::longValue).toArray());return t;}
        public static Layout load(CompoundTag t){var d=new Layout();d.id=t.getString("Id");d.faction=t.getString("Faction");d.creator=t.getString("Creator");d.dimension=t.getString("Dimension");d.replaces=t.getString("Replaces");d.kind=Kind.valueOf(t.getString("Kind"));for(long pos:t.getLongArray("Markers"))d.markers.add(pos);return d;}
    }
    private final Map<String,Claim> claims=new LinkedHashMap<>();private final Map<String,Layout> layouts=new LinkedHashMap<>();private long revision;
    private final Map<String,Set<Long>> nearbyChunks=new HashMap<>();
    private final Map<String,Map<Long,List<Claim>>> localClaims=new HashMap<>();private List<String> playerChunks=List.of();private int proximityTick=Integer.MIN_VALUE;
    /** Only nearby chunks keep a protection lookup; saved claim geometry remains authoritative. */
    public boolean nearby(Level level,BlockPos pos){refreshNearby(level.getServer());return nearbyChunks.getOrDefault(level.dimension().location().toString(),Set.of()).contains(net.minecraft.world.level.ChunkPos.asLong(pos.getX()>>4,pos.getZ()>>4));}
    private void refreshNearby(MinecraftServer server){if(proximityTick==server.getTickCount())return;proximityTick=server.getTickCount();var keys=new ArrayList<String>();for(var p:server.getPlayerList().getPlayers())keys.add(p.level().dimension().location()+"/"+p.chunkPosition().x+"/"+p.chunkPosition().z);Collections.sort(keys);if(keys.equals(playerChunks))return;playerChunks=List.copyOf(keys);nearbyChunks.clear();localClaims.clear();for(var p:server.getPlayerList().getPlayers()){var active=nearbyChunks.computeIfAbsent(p.level().dimension().location().toString(),k->new HashSet<>());for(int z=p.chunkPosition().z-8;z<=p.chunkPosition().z+8;z++)for(int x=p.chunkPosition().x-8;x<=p.chunkPosition().x+8;x++)active.add(net.minecraft.world.level.ChunkPos.asLong(x,z));}}
    private List<Claim> local(Level level,BlockPos pos){String dim=level.dimension().location().toString();int x=pos.getX()>>4,z=pos.getZ()>>4;return localClaims.computeIfAbsent(dim,k->new HashMap<>()).computeIfAbsent(net.minecraft.world.level.ChunkPos.asLong(x,z),k->claims.values().stream().filter(c->c.dimension.equals(dim)&&c.minX()<=(x<<4)+15&&c.maxX()>=(x<<4)&&c.minZ()<=(z<<4)+15&&c.maxZ()>=(z<<4)).toList());}

    public static final ThreadLocal<Boolean> INTERNAL=ThreadLocal.withInitial(()->false);
    public static Territories get(MinecraftServer s){return s.overworld().getDataStorage().computeIfAbsent(Territories::load,Territories::new,"aa_territories");}
    private static Territories load(CompoundTag t){var d=new Territories();for(var e:t.getList("Claims",10)){var c=Claim.load((CompoundTag)e);d.claims.put(c.id,c);}for(var e:t.getList("Layouts",10)){var l=Layout.load((CompoundTag)e);d.layouts.put(l.id,l);}return d;}
    @Override public CompoundTag save(CompoundTag t){var cs=new ListTag();for(var c:claims.values())cs.add(c.save());t.put("Claims",cs);var ls=new ListTag();for(var l:layouts.values())ls.add(l.save());t.put("Layouts",ls);return t;}
    @Override public void setDirty(){super.setDirty();revision++;localClaims.clear();}public long revision(){return revision;}
    public Collection<Claim> all(){return Collections.unmodifiableCollection(claims.values());}public Collection<Layout> layouts(){return Collections.unmodifiableCollection(layouts.values());}
    public Claim at(Level l,BlockPos p){return claims.values().stream().filter(c->c.dimension.equals(l.dimension().location().toString())&&c.contains(p)).min(Comparator.<Claim>comparingInt(c->isCity(c)?0:1).thenComparingLong(Claim::area)).orElse(null);}
    private static boolean isCity(Claim c){return c.kind==Kind.CITY||c.kind==Kind.CAPITAL;}
    public static boolean protectedAt(Level l,BlockPos p){if(l.isClientSide||INTERNAL.get())return false;var d=get(l.getServer());if(!d.nearby(l,p))return false;var candidates=d.local(l,p);
        for(var claim:candidates)if(claim.contains(p)&&net.satinmeat750112.armsandarmistice.war.WarData.exposed(l,p,claim.faction))return false;
        var city=candidates.stream().filter(c->isCity(c)&&c.contains(p)).min(Comparator.comparingLong(Claim::area)).orElse(null);if(city!=null)return city.enabled;return candidates.stream().anyMatch(c->c.contains(p))&&candidates.stream().noneMatch(c->c.contains(p)&&!c.enabled);}
    public static boolean bypass(ServerPlayer p){return p.hasPermissions(2)&&p.getPersistentData().getBoolean("AA_ClaimOverride");}
    public static boolean build(Level l,BlockPos pos,net.minecraft.world.entity.Entity actor){if(!protectedAt(l,pos))return true;if(actor instanceof ServerPlayer p){if(bypass(p))return true;var c=get(p.server).at(l,pos);return FactionData.hasAccess(p,c.faction);}return false;}
    public static boolean storage(Level l,BlockPos pos,ServerPlayer p){if(!protectedAt(l,pos)||bypass(p))return true;var c=get(p.server).at(l,pos);return FactionData.hasAccess(p,c.faction);}
    public static String selectedFaction(ServerPlayer p){String id=p.getPersistentData().getString("AA_ClaimFaction");if(id.isEmpty()&&p.getTeam()!=null)id=p.getTeam().getName();if(p.server.getScoreboard().getPlayerTeam(id)==null||!PublicFactions.canManage(p,id))throw new IllegalArgumentException("Select your faction in /factionmenu > Territory > Get border tools.");return id;}
    public static void giveTools(ServerPlayer p,String faction){if(!PublicFactions.canManage(p,faction)||p.server.getScoreboard().getPlayerTeam(faction)==null)throw new IllegalArgumentException("Faction leader or operator required.");var missing=new ArrayList<net.minecraft.world.item.Item>();for(var tool:java.util.stream.Stream.concat(BorderBlocks.TOOLS.values().stream(),java.util.stream.Stream.of(BorderBlocks.EDIT_STAFF,BorderBlocks.ERASER)).toList())if(!p.getInventory().contains(new net.minecraft.world.item.ItemStack(tool.get())))missing.add(tool.get());int empty=0;for(var s:p.getInventory().items)if(s.isEmpty())empty++;if(empty<missing.size())throw new IllegalArgumentException("Free "+missing.size()+" inventory slots.");p.getPersistentData().putString("AA_ClaimFaction",faction);p.getPersistentData().remove("AA_BorderLayout");for(var item:missing)p.getInventory().add(new net.minecraft.world.item.ItemStack(item));p.sendSystemMessage(Component.literal("Place a continuous border ring, stand inside it holding its border tool, then /claim. Unclaimed borders persist."));ClaimNetwork.sync(p);}
    private static String dimension(ServerPlayer p){return p.level().dimension().location().toString();}
    private Layout markerLayout(String dimension,BlockPos pos){return layouts.values().stream().filter(l->l.dimension.equals(dimension)&&l.markers.contains(pos.asLong())).findFirst().orElse(null);}
    private Claim markerClaim(String dimension,BlockPos pos){return claims.values().stream().filter(c->c.dimension.equals(dimension)&&layouts.values().stream().noneMatch(l->l.replaces.equals(c.id))&&Arrays.stream(c.markers).anyMatch(v->v==pos.asLong())).findFirst().orElse(null);}
    public Kind markerKind(String dimension,BlockPos pos){var layout=markerLayout(dimension,pos);if(layout!=null)return layout.kind;var claim=markerClaim(dimension,pos);return claim==null?null:claim.kind;}
    /** Select ghost geometry independently of the world block occupying the same space. */
    public BlockPos rayMarker(ServerPlayer p,Kind kind,double reach){
        var eye=p.getEyePosition();var end=eye.add(p.getLookAngle().scale(reach));double nearest=reach*reach;BlockPos result=null;
        var positions=new ArrayList<Long>();String dim=dimension(p);var edited=new HashSet<String>();
        for(var l:layouts.values()){if(!l.replaces.isEmpty())edited.add(l.replaces);if(l.dimension.equals(dim)&&l.kind==kind)positions.addAll(l.markers);}
        for(var c:claims.values())if(!edited.contains(c.id)&&c.dimension.equals(dim)&&c.kind==kind)for(long v:c.markers)positions.add(v);
        for(long v:positions){var pos=BlockPos.of(v);if(pos.distToCenterSqr(eye)>Math.pow(reach+2,2))continue;var hit=new net.minecraft.world.phys.AABB(pos).clip(eye,end);if(hit.isPresent()&&eye.distanceToSqr(hit.get())<=nearest){nearest=eye.distanceToSqr(hit.get());result=pos;}}
        return result;
    }
    private boolean editable(ServerPlayer p,Layout l){return p.hasPermissions(2)||!l.faction.isEmpty()&&PublicFactions.isLeader(p,l.faction);}
    public static BlockPos surface(Level level,int x,int z) {
        int top=level.getHeight(net.minecraft.world.level.levelgen.Heightmap.Types.WORLD_SURFACE,x,z)-1;
        for(int y=Math.min(top,level.getMaxBuildHeight()-2);y>=level.getMinBuildHeight();y--){var ground=new BlockPos(x,y,z);var state=level.getBlockState(ground);
            if(!(state.getBlock() instanceof BorderBlock)&&!state.getCollisionShape(level,ground).isEmpty())return ground.above();}
        throw new IllegalArgumentException("There is no solid ground in this column.");
    }
    public static String toolFaction(ServerPlayer p,boolean admin) {
        if(admin){if(!p.hasPermissions(2))throw new IllegalArgumentException("This tool is operator only.");try{return selectedFaction(p);}catch(IllegalArgumentException ignored){return "";}}
        if(p.getTeam()==null||!PublicFactions.isLeader(p,p.getTeam().getName()))throw new IllegalArgumentException("Only the faction leader can use this tool.");
        return p.getTeam().getName();
    }
    public void checkToolColumn(ServerPlayer p,Kind kind,BlockPos pos,boolean admin) {
        String faction=toolFaction(p,admin);if(p.level().isOutsideBuildHeight(pos)||!p.level().getWorldBorder().isWithinBounds(pos))throw new IllegalArgumentException("Target is outside the world.");
        Kind existing=markerKind(dimension(p),pos);
        if(existing!=null){if(existing!=kind)throw new IllegalArgumentException("A different border type occupies this position.");checkErase(p,kind,pos,admin);return;}
        var ground=pos.below();if(p.level().getBlockState(ground).getBlock() instanceof BorderBlock||p.level().getBlockState(ground).getCollisionShape(p.level(),ground).isEmpty())throw new IllegalArgumentException("Borders must sit on top of a solid block.");
        if(!admin)for(var c:claims.values())if(c.dimension.equals(dimension(p))&&c.contains(pos)&&!c.faction.equals(faction))throw new IllegalArgumentException("Another faction owns this territory.");
    }
    public void placeTool(ServerPlayer p,Kind kind,BlockPos pos,boolean admin) {
        checkToolColumn(p,kind,pos,admin);if(markerKind(dimension(p),pos)==kind)return;
        placeOwned(p,kind,pos,toolFaction(p,admin),admin);
    }
    public void checkErase(ServerPlayer p,Kind kind,BlockPos pos,boolean admin) {
        String faction=toolFaction(p,admin);var layout=markerLayout(dimension(p),pos);var claim=layout==null?markerClaim(dimension(p),pos):null;
        if(markerKind(dimension(p),pos)!=kind)throw new IllegalArgumentException("Aim at the border type held in your off-hand.");
        String owner=layout!=null?layout.faction:claim!=null?claim.faction:"";
        if(!admin&&(owner.isEmpty()||!owner.equals(faction)))throw new IllegalArgumentException("You can erase only borders owned by your faction.");
    }
    public void eraseTool(ServerPlayer p,Kind kind,BlockPos pos,boolean admin){checkErase(p,kind,pos,admin);breakBorder(p,pos);}
    public void place(ServerPlayer p,Kind kind,BlockPos pos){
        String faction="";try{faction=selectedFaction(p);}catch(IllegalArgumentException ignored){}
        if(faction.isEmpty()&&!p.hasPermissions(2))throw new IllegalArgumentException("Only a faction leader or operator may place borders.");
        if(!build(p.level(),pos,p)&&!p.hasPermissions(2))throw new IllegalArgumentException("Another faction protects this position.");
        placeOwned(p,kind,pos,faction,false);
    }
    private static boolean adjacent(Collection<Long> markers,BlockPos pos){return markers.stream().map(BlockPos::of).anyMatch(q->Math.abs((long)q.getX()-pos.getX())+Math.abs((long)q.getZ()-pos.getZ())==1);}
    private void placeOwned(ServerPlayer p,Kind kind,BlockPos pos,String faction,boolean adminTool){
        if(p.level().isOutsideBuildHeight(pos)||!p.level().getWorldBorder().isWithinBounds(pos))throw new IllegalArgumentException("Choose a border position inside the world.");
        if(markerKind(dimension(p),pos)!=null)throw new IllegalArgumentException("A border marker already exists here.");
        var below=pos.below();if(p.level().getBlockState(below).getBlock() instanceof BorderBlock||p.level().getBlockState(below).getCollisionShape(p.level(),below).isEmpty())throw new IllegalArgumentException("Borders must sit on top of solid blocks.");
        var touching=new ArrayList<Layout>();var attached=new ArrayList<Claim>();var edited=new HashSet<String>();for(var l:layouts.values())if(!l.replaces.isEmpty())edited.add(l.replaces);
        for(var l:layouts.values())if(l.dimension.equals(dimension(p))&&l.kind==kind&&adjacent(l.markers,pos))touching.add(l);
        for(var c:claims.values())if(!edited.contains(c.id)&&c.dimension.equals(dimension(p))&&c.kind==kind&&adjacent(Arrays.stream(c.markers).boxed().toList(),pos))attached.add(c);
        // The active layout is deliberately ignored: disconnected blocks start separate rings.
        var owners=new HashSet<String>();var replacements=new HashSet<String>();var combined=new LinkedHashSet<Long>();
        for(var l:touching){owners.add(l.faction);if(!l.replaces.isEmpty())replacements.add(l.replaces);combined.addAll(l.markers);}
        for(var c:attached){owners.add(c.faction);replacements.add(c.id);for(long v:c.markers)combined.add(v);}
        if(owners.size()>1||replacements.size()>1)throw new IllegalArgumentException("Keep separately owned or claimed rings apart.");
        if(!owners.isEmpty()){String owner=owners.iterator().next();if(!owner.equals(faction)&&!adminTool)throw new IllegalArgumentException("This border belongs to another ring owner.");faction=owner;}
        for(long v:combined){var q=BlockPos.of(v);if(q.getX()==pos.getX()&&q.getZ()==pos.getZ())throw new IllegalArgumentException("Only one border block per X/Z column in a ring.");}
        if(combined.size()>=8192||totalMarkers()>=65536)throw new IllegalArgumentException("Border block limit reached.");
        if(touching.isEmpty()&&attached.isEmpty()&&layouts.size()>=4096)throw new IllegalArgumentException("Unclaimed border limit reached.");
        // Markers exist only in saved territory data; never replace or notify world blocks.
        Layout layout;if(!attached.isEmpty())layout=beginEdit(attached.get(0));else if(!touching.isEmpty())layout=touching.get(0);else{layout=new Layout();layout.faction=faction;layout.creator=p.getUUID().toString();layout.dimension=dimension(p);layout.kind=kind;layouts.put(layout.id,layout);}
        if(!replacements.isEmpty())layout.replaces=replacements.iterator().next();
        for(var other:touching)if(other!=layout)layouts.remove(other.id);
        layout.markers.addAll(combined);layout.markers.add(pos.asLong());p.getPersistentData().putString("AA_BorderLayout",layout.id);setDirty();
    }
    /** Split disconnected saved drafts only at /claim, never flood-fill while painting. */
    private void splitRings(ServerPlayer p,Kind kind,String faction){
        for(var layout:new ArrayList<>(layouts.values()))if(layout.dimension.equals(dimension(p))&&layout.kind==kind&&(layout.faction.isEmpty()||layout.faction.equals(faction))){
            var byColumn=new HashMap<Long,Long>();for(long v:layout.markers){var q=BlockPos.of(v);byColumn.put(RingShape.column(q.getX(),q.getZ()),v);}
            var parts=BorderPath.components(byColumn.keySet());if(parts.size()<2)continue;
            Set<Long> keep=parts.stream().max(Comparator.comparingInt(Set::size)).orElseThrow();
            for(var part:parts)try{var enclosed=RingShape.enclose(part);int x=p.getBlockX()-enclosed.minX(),z=p.getBlockZ()-enclosed.minZ();if(x>=0&&z>=0&&x<enclosed.width()&&z<enclosed.depth()&&enclosed.cells().get(z*enclosed.width()+x)){keep=part;break;}}catch(IllegalArgumentException ignored){}
            if(layouts.size()+parts.size()-1>4096)throw new IllegalArgumentException("Too many independent border rings.");
            layout.markers.clear();for(long col:keep)layout.markers.add(byColumn.get(col));
            for(var part:parts)if(part!=keep){var other=new Layout();other.faction=layout.faction;other.creator=layout.creator;other.dimension=layout.dimension;other.kind=layout.kind;for(long col:part)other.markers.add(byColumn.get(col));layouts.put(other.id,other);}
            setDirty();
        }
    }
    private long totalMarkers(){var edited=new HashSet<String>();for(var l:layouts.values())if(!l.replaces.isEmpty())edited.add(l.replaces);return layouts.values().stream().mapToLong(l->l.markers.size()).sum()+claims.values().stream().filter(c->!edited.contains(c.id)).mapToLong(c->c.markers.length).sum();}
    public void breakBorder(ServerPlayer p,BlockPos pos){
        if(p.getMainHandItem().getItem() instanceof BorderEditItem tool){if(!tool.eraser)throw new IllegalArgumentException("Use the eraser to delete borders.");var kind=BorderBlocks.offhandKind(p);if(kind==null)throw new IllegalArgumentException("Hold the border type in your off-hand.");checkErase(p,kind,pos,tool.admin);}
        if(!BorderBlocks.held(p))throw new IllegalArgumentException("Hold a border tool to remove border blocks.");String dim=dimension(p);var layout=markerLayout(dim,pos);var claim=markerClaim(dim,pos);
        if(layout!=null&&!editable(p,layout)||layout==null&&claim!=null&&!PublicFactions.canManage(p,claim.faction)||layout==null&&claim==null&&!p.hasPermissions(2))throw new IllegalArgumentException("Only the owning faction leader or an operator can break this border.");
        if(layout==null&&claim!=null){layout=beginEdit(claim);p.displayClientMessage(Component.literal("Border edited. Run /claim to check and update its protection."),true);}
        if(layout!=null){layout.markers.remove(pos.asLong());p.getPersistentData().putString("AA_BorderLayout",layout.id);p.getPersistentData().putString("AA_ClaimFaction",layout.faction);if(layout.markers.isEmpty()&&layout.replaces.isEmpty())layouts.remove(layout.id);}
        clear(p.level(),pos);setDirty();
    }
    private Layout beginEdit(Claim c){var l=layouts.values().stream().filter(v->v.replaces.equals(c.id)).findFirst().orElse(null);if(l==null){l=new Layout();l.faction=c.faction;l.dimension=c.dimension;l.kind=c.kind;l.replaces=c.id;for(long v:c.markers)l.markers.add(v);layouts.put(l.id,l);}return l;}
    /** Cities and capitals survive country/province ring damage independently. */
    private void resetBroken(MinecraftServer server,Claim broken){
        var reset=new ArrayList<Claim>();for(var c:claims.values())if(c.id.equals(broken.id)||broken.kind==Kind.COUNTRY&&c.kind==Kind.PROVINCE&&c.faction.equals(broken.faction)&&broken.contains(c))reset.add(c);
        for(var c:reset){String faction=c.faction;var layout=release(server,c);layout.faction=faction;}
        setDirty();
    }
    /** Also catches vanilla /team remove and old pending edits from earlier saves. */
    public void reconcile(MinecraftServer server){var missing=new HashSet<String>();for(var c:claims.values())if(server.getScoreboard().getPlayerTeam(c.faction)==null)missing.add(c.faction);for(var l:layouts.values())if(!l.faction.isEmpty()&&server.getScoreboard().getPlayerTeam(l.faction)==null)missing.add(l.faction);for(String id:missing)deleteFaction(server,id);
        // City ownership is explicit and never inferred from a surrounding country ring.
        var data=FactionData.get(server);for(var team:server.getScoreboard().getPlayerTeams()){var cities=data.metadata(team.getName()).getCompound("Cities");for(String key:cities.getAllKeys()){var city=cities.getCompound(key);if(!city.getString("OwnerFaction").equals(team.getName())){city.putString("OwnerFaction",team.getName());data.setDirty();}}}

    }
    public void transfer(ServerPlayer admin,String id,String destination){
        var selected=claims.get(id);if(selected==null)throw new IllegalArgumentException("Claim no longer exists.");
        if(!PublicFactions.canManage(admin,selected.faction))throw new IllegalArgumentException("Only the owning faction leader or an operator can transfer land.");
        if(!selected.dimension.equals(dimension(admin))||!selected.contains(admin.blockPosition()))throw new IllegalArgumentException("You must stand inside the selected territory ring to transfer it.");
        String[] selection=destination.split("\\|",-1);
        if(selection.length!=2)throw new IllegalArgumentException("Select a player from the transfer menu.");
        var recipient=net.satinmeat750112.armsandarmistice.admin.FactionPlayerSelection.resolve(admin.server,UUID.fromString(selection[0]));
        var board=admin.server.getScoreboard();var team=board.getPlayersTeam(recipient.getName());
        if(team==null)throw new IllegalArgumentException("The selected player does not belong to a faction.");
        String target=team.getName();
        if(!target.equals(selection[1]))throw new IllegalArgumentException("The selected player's faction changed. Select the player again.");
        if(target.equals(selected.faction))throw new IllegalArgumentException("This faction already owns the land.");
        var moving=new ArrayList<Claim>();for(var c:claims.values())if(c.id.equals(id)||c.faction.equals(selected.faction)&&selected.contains(c)&&c.kind.ordinal()>selected.kind.ordinal())moving.add(c);
        var ids=new HashSet<String>();for(var c:moving)ids.add(c.id);
        if(claims.values().stream().filter(c->c.faction.equals(target)).count()+moving.size()>128)throw new IllegalArgumentException("Destination faction would exceed its claim limit.");
        long capitals=moving.stream().filter(c->c.kind==Kind.CAPITAL).count()+claims.values().stream().filter(c->c.faction.equals(target)&&c.kind==Kind.CAPITAL).count();if(capitals>1)throw new IllegalArgumentException("Destination faction already has a capital. Transfer would create two capitals.");
        for(var c:moving){validateCityOwnership(admin.server,c,target,ids);for(var other:claims.values())if(!ids.contains(other.id)&&c.overlaps(other)&&(!other.faction.equals(target)||other.kind==c.kind||(c.kind==Kind.CITY||c.kind==Kind.CAPITAL)&&(other.kind==Kind.CITY||other.kind==Kind.CAPITAL)))throw new IllegalArgumentException("Transfer conflicts with another claim. Transfer the enclosing country instead.");
            if(c.kind!=Kind.COUNTRY&&claims.values().stream().noneMatch(parent->!parent.id.equals(c.id)&&(ids.contains(parent.id)||parent.faction.equals(target))&&parent.contains(c)&&(parent.kind==Kind.COUNTRY||c.kind!=Kind.PROVINCE&&parent.kind==Kind.PROVINCE)))throw new IllegalArgumentException("Destination faction must own the enclosing country/province.");}
        var data=FactionData.get(admin.server);String oldFaction=selected.faction;
        // Validate everything above before changing ownership; city/map records move with the land.
        for(var c:moving){var oldCities=data.metadata(c.faction).getCompound("Cities");var city=oldCities.getCompound(c.id).copy();oldCities.remove(c.id);c.faction=target;if(!city.isEmpty()){city.putString("OwnerFaction",target);var m=data.metadata(target);var cities=m.getCompound("Cities");cities.put(c.id,city);m.put("Cities",cities);}}
        for(var l:layouts.values())if(l.faction.equals(oldFaction)&&l.dimension.equals(selected.dimension)&&!l.markers.isEmpty()&&l.markers.stream().map(BlockPos::of).allMatch(selected::contains))l.faction=target;
        data.setDirty();setDirty();admin.sendSystemMessage(Component.literal("Transferred "+moving.size()+" territory claim(s) to "+team.getDisplayName().getString()+"."));
    }
    private void validateCityOwnership(MinecraftServer server,Claim candidate,String faction,Set<String> authorizedMoving){
        for(var city:claims.values())if(isCity(city)&&!authorizedMoving.contains(city.id)&&!city.faction.equals(faction)&&candidate.overlaps(city)){
            var owner=server.getScoreboard().getPlayerTeam(city.faction);String country=owner==null?city.faction:owner.getDisplayName().getString();
            throw new IllegalArgumentException("False claim: "+city.name+" belongs to "+country+". Move your ring outside its land or complete an authorized land transfer first.");
        }
        // Legacy /set-city records also retain their faction; wrapping a border around their marker cannot take ownership.
        var data=FactionData.get(server);for(var team:server.getScoreboard().getPlayerTeams())if(!team.getName().equals(faction)){
            var cities=data.metadata(team.getName()).getCompound("Cities");for(String key:cities.getAllKeys()){
                var city=cities.getCompound(key);String claim=city.getString("Claim");if(authorizedMoving.contains(key)||authorizedMoving.contains(claim)||claims.containsKey(claim))continue;
                if(candidate.dimension.equals(city.getString("Dimension"))&&candidate.contains(city.getInt("X"),city.getInt("Z")))throw new IllegalArgumentException("False claim: "+city.getString("Name")+" belongs to "+team.getDisplayName().getString()+". Resolve city ownership before claiming this ring.");
            }
        }
    }
    /** Read-only inspection: no ownership changes, chunk loads, or protection recomputation. */
    public CompoundTag inspect(ServerPlayer p){
        Kind kind=BorderBlocks.heldKind(p);String dim=dimension(p);Claim selected=null;boolean draft=false;String status="Claimed";
        // A pending ring of the held type takes priority so failed claims can be diagnosed.
        for(var layout:layouts.values())if(layout.dimension.equals(dim)&&(kind==null||layout.kind==kind)){
            if(layout.markers.isEmpty())continue;int minX=Integer.MAX_VALUE,minZ=Integer.MAX_VALUE,maxX=Integer.MIN_VALUE,maxZ=Integer.MIN_VALUE;
            for(long v:layout.markers){var q=BlockPos.of(v);minX=Math.min(minX,q.getX());maxX=Math.max(maxX,q.getX());minZ=Math.min(minZ,q.getZ());maxZ=Math.max(maxZ,q.getZ());}
            if(p.getBlockX()<minX||p.getBlockX()>maxX||p.getBlockZ()<minZ||p.getBlockZ()>maxZ)continue;
            try{var candidate=shape(layout);if(candidate.contains(p.blockPosition())&&(selected==null||candidate.area()<selected.area())){selected=candidate;draft=true;}}catch(IllegalArgumentException ignored){}
        }
        if(selected==null)selected=claims.values().stream().filter(c->c.dimension.equals(dim)&&c.contains(p.blockPosition())&&(kind==null||c.kind==kind)).min(Comparator.<Claim>comparingInt(c->isCity(c)?0:1).thenComparingLong(Claim::area)).orElse(null);
        if(selected==null)throw new IllegalArgumentException("No matching closed ring or claim here. Stand inside it; hold its border type to select a level.");
        if(draft){status="Unclaimed / pending edit";selected.name=selected.kind.name().toLowerCase(Locale.ROOT)+" ring";}
        try{validateCityOwnership(p.server,selected,selected.faction,Set.of(selected.id));}catch(IllegalArgumentException ex){status=ex.getMessage();}
        var out=selected.save(true);var team=p.server.getScoreboard().getPlayerTeam(selected.faction);
        out.putString("Country",team==null?"Unowned":team.getDisplayName().getString());out.putString("Leader",team==null?"None":PublicFactions.leaderName(p.server,selected.faction));
        if(draft)out.putString("Name",selected.kind.name().toLowerCase(Locale.ROOT)+" ring");
        if(isCity(selected)&&!draft){final Claim city=selected;boolean parent=claims.values().stream().anyMatch(c->c.kind==Kind.COUNTRY&&c.faction.equals(city.faction)&&c.contains(city));status=(selected.enabled?"City protection ON":"City protection OFF")+(parent?"":" | Independent city: no surrounding country claim");}
        out.putString("Status",status);out.putBoolean("Draft",draft);return out;
    }
    private Claim shape(Layout l){var columns=new HashSet<Long>();for(long v:l.markers){var p=BlockPos.of(v);columns.add(RingShape.column(p.getX(),p.getZ()));}var ring=RingShape.enclose(columns);var c=new Claim();c.id=l.replaces.isEmpty()?UUID.randomUUID().toString():l.replaces;c.dimension=l.dimension;c.kind=l.kind;c.faction=l.faction;c.first=new BlockPos(ring.minX(),0,ring.minZ());c.second=new BlockPos(ring.minX()+ring.width()-1,0,ring.minZ()+ring.depth()-1);c.cells=ring.cells();c.markers=l.markers.stream().mapToLong(Long::longValue).toArray();return c;}
    public void finalizeRing(ServerPlayer p){finalizeRing(p,BorderBlocks.heldKind(p));}
    private void finalizeRing(ServerPlayer p,Kind kind){if(p.getTeam()==null)throw new IllegalArgumentException("Join a faction before claiming territory.");String faction=selectedFaction(p);if(kind==null)throw new IllegalArgumentException("Hold the border tool for the ring you want to claim.");
        splitRings(p,kind,faction);
        var active=layouts.get(p.getPersistentData().getString("AA_BorderLayout"));
        if(active==null)active=layouts.values().stream().filter(l->!l.replaces.isEmpty()&&l.kind==kind&&l.faction.equals(faction)&&l.dimension.equals(dimension(p))&&claims.containsKey(l.replaces)&&claims.get(l.replaces).contains(p.blockPosition())).findFirst().orElse(null);
        if(active!=null&&!active.replaces.isEmpty()&&active.kind==kind&&active.faction.equals(faction)&&active.dimension.equals(dimension(p))&&claims.containsKey(active.replaces)&&claims.get(active.replaces).contains(p.blockPosition())){try{shape(active);}catch(IllegalArgumentException ex){var old=claims.get(active.replaces);if(old!=null)resetBroken(p.server,old);throw new IllegalArgumentException("Claim reset: no enclosed land remains. Cities remain independent.");}}
        Layout chosen=null;Claim candidate=null;String failure="Stand inside a complete unclaimed ring, holding its border tool.";
        for(var l:layouts.values())if(l.dimension.equals(dimension(p))&&l.kind==kind&&(l.faction.isEmpty()||l.faction.equals(faction))){try{var c=shape(l);if(c.contains(p.blockPosition())||!l.replaces.isEmpty()&&claims.containsKey(l.replaces)&&claims.get(l.replaces).contains(p.blockPosition())){if(chosen!=null)throw new IllegalStateException("Multiple rings surround you. Move inside only the intended ring.");chosen=l;candidate=c;}}catch(IllegalArgumentException e){if(l.id.equals(p.getPersistentData().getString("AA_BorderLayout")))failure=e.getMessage();}}
        if(chosen==null)throw new IllegalArgumentException(failure);candidate.faction=faction;var old=claims.get(candidate.id);
        if(old!=null&&!PublicFactions.canManage(p,old.faction))throw new IllegalArgumentException("You cannot edit this claim.");
        if(old==null&&(claims.size()>=4096||claims.values().stream().filter(c->c.faction.equals(faction)).count()>=128))throw new IllegalArgumentException("Claim limit reached.");
        validateCityOwnership(p.server,candidate,faction,Set.of(candidate.id));
        for(var other:claims.values()){if(other.id.equals(candidate.id))continue;if(candidate.overlaps(other)&&(!other.faction.equals(faction)||other.kind==kind||(kind==Kind.CITY||kind==Kind.CAPITAL)&&(other.kind==Kind.CITY||other.kind==Kind.CAPITAL)))throw new IllegalArgumentException("This ring overlaps an incompatible existing territory.");if(old!=null&&old.contains(other)&&other.kind==Kind.PROVINCE&&old.kind==Kind.COUNTRY&&!candidate.contains(other))throw new IllegalArgumentException("The new border would leave a nested territory outside its parent.");}
        if(kind==Kind.CAPITAL&&claims.values().stream().anyMatch(c->c.faction.equals(faction)&&c.kind==Kind.CAPITAL&&!c.id.equals(chosenId(old))))throw new IllegalArgumentException("Your faction already has a capital.");
        final Claim result=candidate;
        if(kind!=Kind.COUNTRY&&claims.values().stream().noneMatch(c->!c.id.equals(result.id)&&c.faction.equals(faction)&&c.contains(result)&&(c.kind==Kind.COUNTRY||kind!=Kind.PROVINCE&&c.kind==Kind.PROVINCE)))throw new IllegalArgumentException("The entire ring and enclosed land must fit inside one country/province.");
        candidate.name=old==null?kind.name().toLowerCase(Locale.ROOT)+" "+(claims.values().stream().filter(c->c.faction.equals(faction)&&c.kind==kind).count()+1):old.name;candidate.enabled=old==null||old.enabled;
        claims.put(candidate.id,candidate);layouts.remove(chosen.id);p.getPersistentData().remove("AA_BorderLayout");setDirty();updateCity(p.server,candidate,p.blockPosition());p.sendSystemMessage(Component.literal("Claim finalized: "+candidate.name+" ("+candidate.area()+" columns)."));
    }
    public void setCity(ServerPlayer p,String name){
        String faction=selectedFaction(p);if(!name.isEmpty()&&(name.isBlank()||name.length()>48||name.chars().anyMatch(Character::isISOControl)))throw new IllegalArgumentException("City name must be 1-48 visible characters.");
        var city=claims.values().stream().filter(c->c.faction.equals(faction)&&c.dimension.equals(dimension(p))&&(c.kind==Kind.CITY||c.kind==Kind.CAPITAL)&&c.contains(p.blockPosition())).findFirst().orElse(null);
        if(city==null)throw new IllegalArgumentException("Claim the closed city border with /claim first, then use /set city <name>.");
        if(!name.isEmpty())manage(p,city.id,"rename",name.strip());updateCity(p.server,city,p.blockPosition());setDirty();p.sendSystemMessage(Component.literal("City set: "+city.name+". Rename it with /set city <name> or the faction menu."));
    }
    private static String chosenId(Claim old){return old==null?"":old.id;}
    private static void updateCity(MinecraftServer s,Claim c,BlockPos inside){if(c.kind!=Kind.CITY&&c.kind!=Kind.CAPITAL)return;var data=FactionData.get(s);var metadata=data.metadata(c.faction);var cities=metadata.getCompound("Cities");var city=cities.getCompound(c.id);city.putString("Name",c.name);city.putString("OwnerFaction",c.faction);city.putString("Dimension",c.dimension);city.putString("Kind",c.kind.name());city.putString("Claim",c.id);city.putInt("X",inside.getX());city.putInt("Y",inside.getY());city.putInt("Z",inside.getZ());cities.put(c.id,city);metadata.put("Cities",cities);data.setDirty();}
    public void manage(ServerPlayer p,String id,String action,String value){var c=claims.get(id);if(c==null||!PublicFactions.canManage(p,c.faction))throw new IllegalArgumentException("Only the owning faction leader or operator can edit this claim.");
        if(action.equals("transfer"))transfer(p,id,value);else if(action.equals("toggle"))c.enabled=!c.enabled;else if(action.equals("rename")){if(value.isBlank()||value.length()>48||value.chars().anyMatch(Character::isISOControl))throw new IllegalArgumentException("Name must be 1-48 characters.");c.name=value.strip();var data=FactionData.get(p.server);var cities=data.metadata(c.faction).getCompound("Cities");if(cities.contains(c.id)){cities.getCompound(c.id).putString("Name",c.name);data.setDirty();}}
        else if(action.equals("remove")){if(claims.values().stream().anyMatch(v->!v.id.equals(c.id)&&c.contains(v)&&v.kind.ordinal()>c.kind.ordinal()))throw new IllegalArgumentException("Remove nested territories first.");release(p.server,c);}else throw new IllegalArgumentException("Unknown claim action.");setDirty();}
    private Layout release(MinecraftServer s,Claim c){var layout=layouts.values().stream().filter(l->l.replaces.equals(c.id)).findFirst().orElse(null);if(layout==null){layout=new Layout();layout.dimension=c.dimension;layout.kind=c.kind;for(long v:c.markers)layout.markers.add(v);layouts.put(layout.id,layout);}layout.faction="";layout.creator="";layout.replaces="";claims.remove(c.id);var data=FactionData.get(s);data.metadata(c.faction).getCompound("Cities").remove(c.id);data.setDirty();return layout;}
    public void deleteFaction(MinecraftServer s,String faction){for(var c:new ArrayList<>(claims.values()))if(c.faction.equals(faction))release(s,c);for(var l:layouts.values())if(l.faction.equals(faction)){l.faction="";l.replaces="";l.creator="";}for(var p:s.getPlayerList().getPlayers())if(p.getPersistentData().getString("AA_ClaimFaction").equals(faction)){p.getPersistentData().remove("AA_ClaimFaction");p.getPersistentData().remove("AA_BorderLayout");}setDirty();}
    /** Abandon construction without erasing the saved ring. Finalized edits require repair or release. */
    public static void cancel(ServerPlayer p){var d=get(p.server);var l=d.layouts.get(p.getPersistentData().getString("AA_BorderLayout"));if(l!=null){if(!d.editable(p,l))throw new IllegalArgumentException("You cannot change this border.");if(!l.replaces.isEmpty())throw new IllegalArgumentException("Repair and /claim the edited ring, or remove its claim in the Territory menu.");l.faction="";d.setDirty();}p.getPersistentData().remove("AA_BorderLayout");p.sendSystemMessage(Component.literal("Unclaimed border blocks remain in the world. Operators can remove them."));}
    public void clearUnclaimed(ServerPlayer p){if(!p.hasPermissions(2))throw new IllegalArgumentException("Operator required.");Kind kind=BorderBlocks.heldKind(p);if(kind==null)throw new IllegalArgumentException("Hold a border tool and look at a block of the unclaimed ring.");var hit=rayMarker(p,kind,6);if(hit==null)throw new IllegalArgumentException("Look at an unclaimed border marker within 6 blocks.");var l=markerLayout(dimension(p),hit);if(l==null||!l.replaces.isEmpty())throw new IllegalArgumentException("Remove the claim first, or select an unclaimed ring.");for(long v:l.markers)clear(p.level(),BlockPos.of(v));layouts.remove(l.id);setDirty();p.sendSystemMessage(Component.literal("Unclaimed border removed."));}
    private static void clear(Level level,BlockPos pos){if(!level.hasChunkAt(pos))return;INTERNAL.set(true);try{if(level.getBlockState(pos).getBlock() instanceof BorderBlock)level.removeBlock(pos,false);}finally{INTERNAL.remove();}}
}
