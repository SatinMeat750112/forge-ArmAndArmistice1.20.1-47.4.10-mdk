package net.satinmeat750112.armsandarmistice.entity.custom;
import com.google.gson.*;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.*;
import net.minecraft.world.phys.Vec3;
/** Common movement poses for rendered bones and solid/ballistic element boxes. */
public final class TankTrackMotion {
 public record Bone(Vec3 center,Vec3 pivot,double angle,double base,boolean right,boolean link,double radius) {}
 public record Pose(Vec3 center,double angle) {}
 public final Map<String,Bone> BONES;
 public TankTrackMotion(String resource){BONES=load(resource);RIGHT_COUNT=count(true);LEFT_COUNT=count(false);RIGHT_DIRECTION=direction(true);LEFT_DIRECTION=direction(false);RIGHT_LENGTH=length(true);LEFT_LENGTH=length(false);}
 private static Vec3 vec(JsonArray a){return new Vec3(a.get(0).getAsDouble(),a.get(1).getAsDouble(),a.get(2).getAsDouble());}
 private static Map<String,Bone> load(String resource){try(var in=TankTrackMotion.class.getResourceAsStream("/assets/arms_and_armistice/hitboxes/"+resource+".json");var reader=new InputStreamReader(Objects.requireNonNull(in),StandardCharsets.UTF_8)){var out=new LinkedHashMap<String,Bone>();for(var e:JsonParser.parseReader(reader).getAsJsonObject().entrySet()){var o=e.getValue().getAsJsonObject();out.put(e.getKey(),new Bone(vec(o.getAsJsonArray("center")),vec(o.getAsJsonArray("pivot")),o.get("angle").getAsDouble(),o.get("base").getAsDouble(),o.get("side").getAsString().equals("right"),o.get("link").getAsBoolean(),o.get("radius").getAsDouble()));}return Collections.unmodifiableMap(out);}catch(Exception e){throw new IllegalStateException("Tiger movement data",e);}}
 public double length(boolean right){double d=0;String prefix=right?"rt":"lt";for(int i=1;i<=count(right);i++)d+=BONES.get(prefix+i).center.distanceTo(BONES.get(prefix+(i%count(right)+1)).center);return d;}
 public int count(boolean right){String prefix=right?"rt":"lt";int n=0;while(BONES.containsKey(prefix+(n+1)))n++;return n;}
 private int direction(boolean right){String p=right?"rt":"lt";double lowest=Double.POSITIVE_INFINITY,dz=0;for(int i=1;i<=count(right);i++){Vec3 a=BONES.get(p+i).center,b=BONES.get(p+(i%count(right)+1)).center;double height=(a.y+b.y)/2;if(Math.abs(b.z-a.z)>.01&&height<lowest){lowest=height;dz=b.z-a.z;}}return dz>0?-1:1;}
 public int sequenceDirection(boolean right){return right?RIGHT_DIRECTION:LEFT_DIRECTION;}
 private final int RIGHT_COUNT,LEFT_COUNT,RIGHT_DIRECTION,LEFT_DIRECTION;
 private final double RIGHT_LENGTH,LEFT_LENGTH;
 public double sideX(boolean right){return BONES.get(right?"rt1":"lt1").center.x;}
 public static Vec3 rotate(Vec3 v,double angle){double c=Math.cos(angle),s=Math.sin(angle);return new Vec3(v.x,v.y*c-v.z*s,v.y*s+v.z*c);}
 public static double wrap(double a){return Math.atan2(Math.sin(a),Math.cos(a));}
 public Pose pose(String name,double distance){Bone b=BONES.get(name);if(!b.link)return new Pose(b.pivot,distance/b.radius);
  String prefix=b.right?"rt":"lt";int index=Integer.parseInt(name.substring(2))-1;int count=b.right?RIGHT_COUNT:LEFT_COUNT;double step=distance*sequenceDirection(b.right)*count/(b.right?RIGHT_LENGTH:LEFT_LENGTH);double at=((index+step)%count+count)%count;int i=(int)Math.floor(at);double f=at-i;Bone a=BONES.get(prefix+(i+1)),next=BONES.get(prefix+((i+1)%count+1));
  return new Pose(a.center.lerp(next.center,f),wrap(a.angle+wrap(next.angle-a.angle)*f-b.angle));
 }
 public Vec3 point(String name,Vec3 point,double distance){Bone b=BONES.get(name);Pose p=pose(name,distance);return rotate(point.subtract(b.link?b.center:b.pivot),p.angle).add(p.center);}
}
