package net.satinmeat750112.armsandarmistice.ship;
import java.util.*;
import net.minecraft.core.*;
import net.minecraft.nbt.*;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.phys.Vec3;
/** Bounded voxel compartments. Geometry is rebuilt only after edits, 4096 cells/tick. */
public final class ShipBuoyancy {
 private final BuiltShipEntity ship;
 private boolean dryChanged;
 public void syncDry(){if(!dryChanged)return;dryChanged=false;var bits=new java.util.BitSet();for(var e:water.entrySet())if(e.getValue()<.5F){int i=ShipDrySpace.index(e.getKey());if(i>=0)bits.set(i);}ship.setDryCells(bits.toLongArray());}
 private final Map<BlockPos,Float> water=new HashMap<>();
 private final Set<BlockPos> ballastLeaks=new HashSet<>();
 private boolean sufficientAir;private double seaLevel=Double.NEGATIVE_INFINITY;
 private final Set<BlockPos> initiallyWet=new HashSet<>();
 private List<Room> rooms=List.of();private Job job;private boolean dirty=true,initial=true;private double lift;private int sampleTick;private float flooding;private Map<BlockPos,Double> entryHeights=Map.of();
 private record Room(List<BlockPos> cells,boolean breached){}
 public static double requiredAir(double weight){return Math.max(.25,weight*.15);}
 public ShipBuoyancy(BuiltShipEntity ship){this.ship=ship;}
 public void changed(){dirty=true;job=null;}
 public float flooding(){return flooding;}
 private float trimPitch,trimRoll,lastPitch,lastRoll;
 public float trimPitch(){return trimPitch;} public float trimRoll(){return trimRoll;}
 // Allocate conserved water from the lowest world-space cells upwards.
 static float[] levelWater(double[] bottoms,double volume){float[] result=new float[bottoms.length];if(bottoms.length==0||volume<=0)return result;if(volume>=bottoms.length){Arrays.fill(result,1F);return result;}double low=Arrays.stream(bottoms).min().orElse(0),high=Arrays.stream(bottoms).max().orElse(0)+1;volume=Math.max(0,Math.min(bottoms.length,volume));for(int n=0;n<28;n++){double mid=(low+high)*.5,sum=0;for(double y:bottoms)sum+=Math.max(0,Math.min(1,mid-y));if(sum<volume)low=mid;else high=mid;}for(int i=0;i<result.length;i++)result[i]=(float)Math.max(0,Math.min(1,(low+high)*.5-bottoms[i]));return result;}

 // Runs only on geometry edits. A ruptured submerged tank becomes a local water inlet.
 public void ballastChanged(List<BuiltShipEntity.Part> before,List<BuiltShipEntity.Part> after){
  Set<BlockPos> intact=new HashSet<>();for(var p:after)if(p.state().is(ShipConstruction.BALLAST.get()))intact.add(p.offset());
  ballastLeaks.removeAll(intact);
  for(var p:before)if(p.state().is(ShipConstruction.BALLAST.get())&&!intact.contains(p.offset())){
   BlockPos at=BlockPos.containing(ship.localToWorld(new Vec3(p.offset().getX(),p.offset().getY()+.5,p.offset().getZ())));
   if(ship.level().hasChunkAt(at)&&ship.level().getFluidState(at).is(FluidTags.WATER))ballastLeaks.add(p.offset());
  }
 }
 // Neutral ballast holds depth; flooding can still overcome the remaining air volume.
 public double ballastMotion(double natural,float input){
  if(!sufficientAir||!Double.isFinite(seaLevel))return natural;
  double surface=seaLevel-ship.localBounds().minY-.75;
  if(input<0)return -.055;
  if(input>0)return Math.max(0,Math.min(.045,surface-ship.getY()));
  return ship.getY()<surface-.1?0:natural;
 }
 public void captureInitial(){
  // One bounded snapshot while the assembled blocks still seal the real-world compartments.
  Job bounds=new Job();if(bounds.size==0)return;
  var dry=new java.util.BitSet();
  for(int i=0;i<bounds.size;i++)if(!bounds.solid[i]){BlockPos local=bounds.pos(i),at=BlockPos.containing(ship.localToWorld(new Vec3(local.getX(),local.getY()+.5,local.getZ())));if(ship.level().hasChunkAt(at)&&ship.level().getFluidState(at).is(FluidTags.WATER))initiallyWet.add(local);else if(bounds.interior[i]){int index=ShipDrySpace.index(local);if(index>=0)dry.set(index);}}
  ship.setDryCells(dry.toLongArray());
 }
 private double waterline(){double line=Double.NEGATIVE_INFINITY;for(var p:ship.parts()){
  BlockPos at=BlockPos.containing(ship.localToWorld(new Vec3(p.offset().getX(),p.offset().getY()+.5,p.offset().getZ())));
  for(Direction d:Direction.values()){BlockPos q=at.relative(d);if(!ship.level().hasChunkAt(q))continue;var fluid=ship.level().getFluidState(q);if(fluid.is(FluidTags.WATER))line=Math.max(line,q.getY()+fluid.getHeight(ship.level(),q));}
 }return line;}

 public void save(CompoundTag tag){tag.putLongArray("BallastLeaks",ballastLeaks.stream().mapToLong(BlockPos::asLong).toArray());ListTag list=new ListTag();for(var e:water.entrySet()){CompoundTag row=new CompoundTag();row.putLong("P",e.getKey().asLong());row.putFloat("W",e.getValue());list.add(row);}tag.put("CompartmentWater",list);tag.putLongArray("InitialWet",initiallyWet.stream().mapToLong(BlockPos::asLong).toArray());tag.putBoolean("CompartmentInitialized",!initial);}
 public void load(CompoundTag tag){ballastLeaks.clear();for(long p:tag.getLongArray("BallastLeaks"))if(ballastLeaks.size()<ShipAssembly.MAX_BLOCKS)ballastLeaks.add(BlockPos.of(p));water.clear();for(var v:tag.getList("CompartmentWater",Tag.TAG_COMPOUND)){var t=(CompoundTag)v;float w=t.getFloat("W");if(Float.isFinite(w)&&water.size()<ShipHullCheck.MAX_CELLS)water.put(BlockPos.of(t.getLong("P")),Math.max(0,Math.min(1,w)));}initiallyWet.clear();for(long pos:tag.getLongArray("InitialWet"))initiallyWet.add(BlockPos.of(pos));initial=!tag.getBoolean("CompartmentInitialized");changed();dryChanged=true;syncDry();}
 public double step(){
  if(job==null&&(Math.abs(ship.sinkPitch()-lastPitch)>5||Math.abs(ship.sinkRoll()-lastRoll)>5))dirty=true;
  if(dirty&&job==null){lastPitch=ship.sinkPitch();lastRoll=ship.sinkRoll();job=new Job();dirty=false;}
  if(job!=null){if(!job.run(4096))return 0;rooms=List.copyOf(job.result);entryHeights=job.entries();Set<BlockPos> keep=new HashSet<>();for(Room room:rooms)for(BlockPos p:room.cells){keep.add(p);if(!water.containsKey(p)){BlockPos at=BlockPos.containing(ship.localToWorld(new Vec3(p.getX(),p.getY()+.5,p.getZ())));boolean wet=initial&&initiallyWet.contains(p);water.put(p,wet?1F:0F);}}water.keySet().retainAll(keep);job=null;initial=false;initiallyWet.clear();sampleTick=0;dryChanged=true;}
  if(sampleTick--<=0){sampleTick=19;double drySubmerged=0,totalWater=0;int cells=0;
   double sea=waterline();seaLevel=sea;
   double momentX=0,momentZ=0;
   for(Room room:rooms){int count=room.cells.size();double[] bottoms=new double[count];double volume=0,capacity=0;boolean submergedOpening=false,ballastLeak=false;
    for(int i=0;i<count;i++){BlockPos p=room.cells.get(i);bottoms[i]=ship.localToWorld(new Vec3(p.getX(),p.getY()+.5,p.getZ())).y-.5;volume+=water.getOrDefault(p,0F);if(ballastLeaks.contains(p)&&bottoms[i]<sea)ballastLeak=true;capacity+=Math.max(0,Math.min(1,sea-bottoms[i]));if(room.breached&&ship.getY()+entryHeights.getOrDefault(p,Double.POSITIVE_INFINITY)<sea)submergedOpening=true;}
    // Only the breached room exchanges water. Sealed rooms retain their own air.
    if(submergedOpening||ballastLeak)volume+=Math.max(-count*.025,Math.min(count*.025,capacity-volume));
    float[] levels=levelWater(bottoms,volume);
    for(int i=0;i<count;i++){BlockPos p=room.cells.get(i);float wet=levels[i];if((water.getOrDefault(p,0F)<.5F)!=(wet<.5F))dryChanged=true;water.put(p,wet);totalWater+=wet;cells++;drySubmerged+=(1-wet)*Math.max(0,Math.min(1,sea-bottoms[i]));momentX+=wet*(p.getX()-ship.tiltPivot().x);momentZ+=wet*(p.getZ()-ship.tiltPivot().z);}
   }
   double divisor=Math.max(1,ship.parts().size());trimPitch=(float)net.minecraft.util.Mth.clamp(momentZ/divisor*8,-35,35);trimRoll=(float)net.minecraft.util.Mth.clamp(-momentX/divisor*8,-35,35);
   flooding=cells==0?100:(float)(100*totalWater/cells);
   // Dense structural mass requires enclosed displacement. Full flooding always removes lift.
   double mass=requiredAir(ship.shipWeight());sufficientAir=cells-totalWater>=mass;lift=net.minecraft.util.Mth.clamp((drySubmerged-mass)/mass*.015,-.04,.025);
   if(cells==0)lift=-.04;
  }return lift;
 }
 private final class Job {
  int minX,minY,minZ,nx,ny,nz,size,cursor,head,tail,phase,seed;double[] heights;
  record Flood(int index,double height){}
  PriorityQueue<Flood> floods=new PriorityQueue<>(Comparator.comparingDouble(Flood::height));boolean[] solid,seen,interior;int[] queue;List<BlockPos> region=new ArrayList<>();boolean open;List<Room> result=new ArrayList<>();
  Job(){if(ship.parts().isEmpty()){size=0;return;}int maxX=Integer.MIN_VALUE,maxY=maxX,maxZ=maxX;minX=minY=minZ=Integer.MAX_VALUE;
   for(var p:ship.parts()){BlockPos v=p.offset();minX=Math.min(minX,v.getX());minY=Math.min(minY,v.getY());minZ=Math.min(minZ,v.getZ());maxX=Math.max(maxX,v.getX());maxY=Math.max(maxY,v.getY());maxZ=Math.max(maxZ,v.getZ());}
   minX--;minY--;minZ--;nx=maxX-minX+2;ny=maxY-minY+2;nz=maxZ-minZ+2;long volume=(long)nx*ny*nz;if(volume>ShipHullCheck.MAX_CELLS){size=0;return;}size=(int)volume;solid=new boolean[size];seen=new boolean[size];queue=new int[size];
   for(var p:ship.parts())if(ShipSeals.sealed(p.state(),ship.level(),ship.blockPosition()))solid[index(p.offset().getX()-minX,p.offset().getY()-minY,p.offset().getZ()-minZ)]=true;
   interior=ShipHullCheck.interior(solid,nx,ny,nz);
  }
  int index(int x,int y,int z){return (y*nz+z)*nx+x;}
  BlockPos pos(int i){return new BlockPos(minX+i%nx,minY+i/(nx*nz),minZ+(i/nx)%nz);}
  boolean run(int budget){if(size==0)return true;if(phase>0)return spill(budget);while(budget-->0){
   if(head==tail){if(!region.isEmpty()){if(!open)result.add(new Room(List.copyOf(region),false));else {var old=region.stream().filter(p->water.containsKey(p)||interior[index(p.getX()-minX,p.getY()-minY,p.getZ()-minZ)]).toList();if(!old.isEmpty())result.add(new Room(old,true));}region.clear();}while(cursor<size&&(seen[cursor]||solid[cursor]))cursor++;if(cursor==size){phase=1;heights=new double[size];Arrays.fill(heights,Double.POSITIVE_INFINITY);return false;}head=0;tail=0;queue[tail++]=cursor;seen[cursor]=true;open=false;}
   int i=queue[head++],x=i%nx,y=i/(nx*nz),z=(i/nx)%nz;BlockPos p=pos(i);region.add(p);if(x==0||y==0||z==0||x==nx-1||y==ny-1||z==nz-1)open=true;
   if(x>0)add(i-1);if(x+1<nx)add(i+1);if(y>0)add(i-nx*nz);if(y+1<ny)add(i+nx*nz);if(z>0)add(i-nx);if(z+1<nz)add(i+nx);
  }return false;}
  // Lowest possible water entry height through any opening; a deck opening above
  // the waterline therefore does not flood a compartment below it.
  boolean spill(int budget){while(budget-->0){if(phase==1){if(seed==size){phase=2;continue;}int i=seed++,x=i%nx,y=i/(nx*nz),z=(i/nx)%nz;if(!solid[i]&&(x==0||y==0||z==0||x==nx-1||y==ny-1||z==nz-1)){heights[i]=height(i);floods.add(new Flood(i,heights[i]));}continue;}
   if(floods.isEmpty())return true;Flood f=floods.remove();int i=f.index;if(f.height!=heights[i])continue;int x=i%nx,y=i/(nx*nz),z=(i/nx)%nz;
   if(x>0)flow(i-1,f.height);if(x+1<nx)flow(i+1,f.height);if(y>0)flow(i-nx*nz,f.height);if(y+1<ny)flow(i+nx*nz,f.height);if(z>0)flow(i-nx,f.height);if(z+1<nz)flow(i+nx,f.height);
  }return false;}
  double height(int i){BlockPos p=pos(i);return ship.localToWorld(new Vec3(p.getX(),p.getY()+.5,p.getZ())).y-ship.getY()-.5;}
  void flow(int i,double height){if(solid[i])return;double next=Math.max(height,height(i));if(next<heights[i]){heights[i]=next;floods.add(new Flood(i,next));}}
  Map<BlockPos,Double> entries(){Map<BlockPos,Double> out=new HashMap<>();if(heights!=null)for(Room room:result)if(room.breached)for(BlockPos p:room.cells)out.put(p,heights[index(p.getX()-minX,p.getY()-minY,p.getZ()-minZ)]);return out;}
  void add(int i){if(!seen[i]&&!solid[i]){seen[i]=true;queue[tail++]=i;}}
 }
}
