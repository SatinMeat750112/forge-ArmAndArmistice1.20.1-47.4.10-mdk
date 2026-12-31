package net.satinmeat750112.armsandarmistice.ship;
import java.util.*;import net.minecraft.core.*;import net.minecraft.server.level.ServerLevel;import net.minecraft.tags.FluidTags;import net.minecraft.world.level.block.state.BlockState;
/** Bounded water-reachability check. Run only on explicit creation checks, never every tick. */
public final class ShipHullCheck {
 public static final int MAX_CELLS=1_048_576;
 public record Result(boolean safe,String message,long[] breaches){}
 public static Result inspect(ServerLevel level,Map<BlockPos,BlockState> blocks){
  if(blocks.isEmpty())return new Result(false,"Hull check: no connected build.",new long[0]);
  int ax=Integer.MAX_VALUE,ay=ax,az=ax,bx=Integer.MIN_VALUE,by=bx,bz=bx;double sea=Double.NEGATIVE_INFINITY;
  for(var p:blocks.keySet()){ax=Math.min(ax,p.getX());ay=Math.min(ay,p.getY());az=Math.min(az,p.getZ());bx=Math.max(bx,p.getX());by=Math.max(by,p.getY());bz=Math.max(bz,p.getZ());
   for(var d:Direction.values()){var q=p.relative(d);if(!level.hasChunkAt(q))return new Result(false,"Hull check: load surrounding chunks.",new long[0]);var f=level.getFluidState(q);if(f.is(FluidTags.WATER))sea=Math.max(sea,q.getY()+f.getHeight(level,q));}
  }
  if(!Double.isFinite(sea))return new Result(false,"Hull check: place the ship in water.",new long[0]);
  ax--;ay--;az--;int nx=bx-ax+2,ny=by-ay+2,nz=bz-az+2;long volume=(long)nx*ny*nz;
  if(volume>MAX_CELLS)return new Result(false,"Hull check: build spans too much volume.",new long[0]);
  boolean[] solid=new boolean[(int)volume];for(var e:blocks.entrySet())if(ShipSeals.sealed(e.getValue(),level,e.getKey())){var p=e.getKey();solid[((p.getY()-ay)*nz+p.getZ()-az)*nx+p.getX()-ax]=true;}
  int[] holes=find(solid,nx,ny,nz,(int)Math.ceil(sea-ay));long[] positions=new long[Math.min(holes.length,2048)];
  for(int j=0;j<positions.length;j++){int i=holes[j];positions[j]=new BlockPos(ax+i%nx,ay+i/(nx*nz),az+(i/nx)%nz).asLong();}
  String message=holes.length==0?"Hull sealed below waterline.":"Hull breach: repair yellow water-entry gaps before launch ("+holes.length+").";
  // Reuse the bounded hull grid; no temporary entity or continuous world scan.
  boolean[] inside=interior(solid,nx,ny,nz);int air=0;boolean loaded=true;
  for(int i=0;i<inside.length;i++)if(inside[i]){
   BlockPos at=new BlockPos(ax+i%nx,ay+i/(nx*nz),az+(i/nx)%nz);
   if(!level.hasChunkAt(at)){loaded=false;break;}
   if(!level.getFluidState(at).is(FluidTags.WATER))air++;
  }
  double weight=blocks.values().stream().mapToDouble(ShipConstruction::weight).sum();
  if(loaded&&air<ShipBuoyancy.requiredAir(weight))message="WARNING: Too heavy to float! Air "+air+" / "+(int)Math.ceil(ShipBuoyancy.requiredAir(weight))+" needed. Reduce armor or enlarge dry compartments. "+message;
  return new Result(holes.length==0,message,positions);
 }
 // Candidate interior has a floor and walls in at least three horizontal directions.
 // This recognizes a missing hull face without treating all exterior ocean as a room.
 static boolean[] interior(boolean[] solid,int nx,int ny,int nz){int size=solid.length;byte[] walls=new byte[size];boolean[] floor=new boolean[size];
  for(int y=0;y<ny;y++)for(int z=0;z<nz;z++){boolean seen=false;for(int x=0;x<nx;x++){int i=(y*nz+z)*nx+x;if(seen)walls[i]++;seen|=solid[i];}seen=false;for(int x=nx-1;x>=0;x--){int i=(y*nz+z)*nx+x;if(seen)walls[i]++;seen|=solid[i];}}
  for(int y=0;y<ny;y++)for(int x=0;x<nx;x++){boolean seen=false;for(int z=0;z<nz;z++){int i=(y*nz+z)*nx+x;if(seen)walls[i]++;seen|=solid[i];}seen=false;for(int z=nz-1;z>=0;z--){int i=(y*nz+z)*nx+x;if(seen)walls[i]++;seen|=solid[i];}}
  for(int z=0;z<nz;z++)for(int x=0;x<nx;x++){boolean seen=false;for(int y=0;y<ny;y++){int i=(y*nz+z)*nx+x;floor[i]=seen;seen|=solid[i];}}
boolean[] result=new boolean[size];for(int i=0;i<size;i++)result[i]=!solid[i]&&floor[i]&&walls[i]>=3;return result;}
 static int[] find(boolean[] solid,int nx,int ny,int nz,int waterTop){int size=solid.length;boolean[] interior=interior(solid,nx,ny,nz);
  int[] parent=new int[size],queue=new int[size];Arrays.fill(parent,-2);int head=0,tail=0;int[] neighbors=new int[6];
  for(int i=0;i<size;i++){int x=i%nx,y=i/(nx*nz),z=(i/nx)%nz;if(!solid[i]&&y<waterTop&&(x==0||x==nx-1||y==0||z==0||z==nz-1)){parent[i]=-1;queue[tail++]=i;}}
  while(head<tail){int i=queue[head++],x=i%nx,y=i/(nx*nz),z=(i/nx)%nz;
   neighbors[0]=x>0?i-1:-1;neighbors[1]=x+1<nx?i+1:-1;neighbors[2]=y>0?i-nx*nz:-1;neighbors[3]=y+1<Math.min(ny,waterTop)?i+nx*nz:-1;neighbors[4]=z>0?i-nx:-1;neighbors[5]=z+1<nz?i+nx:-1;
   for(int j:neighbors)if(j>=0&&!solid[j]&&parent[j]==-2){parent[j]=i;queue[tail++]=j;}
  }
  var holes=new LinkedHashSet<Integer>();
  for(int i=0;i<size;i++)if(interior[i]&&parent[i]>=0){int p=i,q=parent[p];while(q>=0&&interior[q]){p=q;q=parent[p];}holes.add(p);if(q>=0&&q/(nx*nz)<p/(nx*nz))holes.add(q);}
  return holes.stream().mapToInt(Integer::intValue).toArray();
 }
}
