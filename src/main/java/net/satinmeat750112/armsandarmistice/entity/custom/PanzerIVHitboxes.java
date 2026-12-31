package net.satinmeat750112.armsandarmistice.entity.custom;

import com.google.gson.*;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.*;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.*;
import net.satinmeat750112.armsandarmistice.entity.ModEntities;

/** Shared named Blockbench elements for Panzer IV, Churchill III and Tiger H1, with a 0.01-block margin on each face. */
public final class PanzerIVHitboxes {
    public record Element(String name,String motion,M4ShermanEntity.HitboxPart part,double mm,Vec3 center,Vec3[] axes,double[] half) {}
    public record Box(Element element,Vec3 center,Vec3[] axes,Vec3[] corners,AABB bounds) {}
    public record Hit(Vec3 point,Vec3 normal,Element element) {}
    private record Cache(Vec3 position,float yaw,float turret,float pitch,float chassis,float roll,float leftDistance,float rightDistance,float rearYaw,float rearPitch,List<Box> boxes) {}
    private static final List<Element> A7V_ELEMENTS=load("a7v");
    private static final Map<String,List<Element>> INTERNAL=new java.util.concurrent.ConcurrentHashMap<>();
    private static final List<Element> MARK_ELEMENTS=load("mark_v");
    private static final List<Element> ELEMENTS=load("panzer_iv_f2");
    private static final List<Element> CHURCHILL_ELEMENTS=load("churchill_iii");
    private static final Map<String,List<Element>> L3_ELEMENTS=Map.of("l3_35",load("l3_35"),"l3_33",load("l3_33"),"l3_33_flamethrower",load("l3_33_flamethrower"));
    private static final List<Element> TIGER_II_ELEMENTS=load("tiger_ii");
    static final Vec3 TIGER_II_ROOT=new Vec3(-9.374999998534861e-07,0.48609375,0.4614782884933726);
    static final Vec3 TIGER_II_TURRET=new Vec3(0.09892968750000015,2.2783518750000002,-0.023304836506627458);
    static final Vec3 TIGER_II_GUN=new Vec3(-8.906249999985349e-05,2.466894375,1.7342789134933725);
    private static final List<Element> T34_ELEMENTS=load("t34_85");
    private static final List<Element> TIGER_ELEMENTS=load("tiger_h1_var2");
    private static final Map<M4ShermanEntity,Cache> CACHE=Collections.synchronizedMap(new WeakHashMap<>());
    private static final Vec3 ROOT=new Vec3(0,2.813438786884/16,4.15/16);
    private static final Vec3 TURRET=new Vec3(0,28.613438786884/16,-1.01/16);
    private static final Vec3 GUN=new Vec3(-.25986/16,33.464938786884/16,16.48646/16);
    private static final Vec3 CHURCHILL_ROOT=new Vec3(0.0,0.018513125,0.6753252703125);
    private static final Vec3 CHURCHILL_TURRET=new Vec3(0.0066849999999999965,1.3757475000000001,0.27703839531249996);
    private static final Vec3 CHURCHILL_GUN=new Vec3(0.013369999999999993,1.899896875,1.0635833953125);
    private static final Vec3 TIGER_ROOT=new Vec3(0,0,0);
    private static final Vec3 TIGER_TURRET=new Vec3(0.018356249999999998,1.7957450000000001,0.2639343744375);
    private static final Vec3 TIGER_GUN=new Vec3(0.004293749999999999,2.176844375,1.4976018744374997);
    private static final Vec3 T34_ROOT=new Vec3(0.0,0.11711840233995044,2.470899052640168);
    private static final Vec3 T34_TURRET=new Vec3(0.0,1.9071184023399503,0.9605865526401682);
    private static final Vec3 T34_GUN=new Vec3(0.0,2.0637434023399504,1.9898365526401682);
    public static boolean applies(Entity entity) {return entity instanceof TigerIIEntity || entity instanceof A7VEntity || entity instanceof MarkVEntity || entity instanceof L335Entity || entity.getType()==ModEntities.T34_85.get() || entity.getType()==ModEntities.TIGER_H1_VAR2.get() || entity.getType()==ModEntities.PANZER_IV_F2.get() || entity.getType()==ModEntities.CHURCHILL_III.get();}
    private static Vec3 vec(JsonArray a) {return new Vec3(a.get(0).getAsDouble(),a.get(1).getAsDouble(),a.get(2).getAsDouble());}
    private static List<Element> load(String model) {
        try(var stream=Objects.requireNonNull(PanzerIVHitboxes.class.getResourceAsStream("/assets/arms_and_armistice/hitboxes/"+model+".json"));
            var reader=new InputStreamReader(stream,StandardCharsets.UTF_8)) {
            List<Element> out=new ArrayList<>();
            for(var row:JsonParser.parseReader(reader).getAsJsonArray()) {
                var o=row.getAsJsonObject();var a=o.getAsJsonArray("axes");var h=o.getAsJsonArray("half");
                out.add(new Element(o.get("name").getAsString(),o.get("motion").getAsString(),M4ShermanEntity.HitboxPart.valueOf(o.get("part").getAsString()),o.get("mm").getAsDouble(),vec(o.getAsJsonArray("center")),
                    new Vec3[]{vec(a.get(0).getAsJsonArray()),vec(a.get(1).getAsJsonArray()),vec(a.get(2).getAsJsonArray())},new double[]{h.get(0).getAsDouble(),h.get(1).getAsDouble(),h.get(2).getAsDouble()}));
            }
            return List.copyOf(out);
        } catch(Exception e) {throw new IllegalStateException("Cannot load element hitboxes: "+model,e);}
    }
    private static Vec3 world(M4ShermanEntity tank,Vec3 p,String motion) {
        if(tank instanceof TrackedTankEntity t&&t.getTrackMotion().BONES.containsKey(motion)){
            p=t.getTrackMotion().point(motion,p,t.trackDistance(t.getTrackMotion().BONES.get(motion).right(),1));motion="hull";
        }
        boolean churchill=tank.getType()==ModEntities.CHURCHILL_III.get();
        boolean tiger=tank.getType()==ModEntities.TIGER_H1_VAR2.get();
        boolean t34=tank.getType()==ModEntities.T34_85.get();
        Vec3 root=tank instanceof TigerIIEntity?TIGER_II_ROOT:t34?T34_ROOT:tiger?TIGER_ROOT:churchill?CHURCHILL_ROOT:ROOT, turret=tank instanceof TigerIIEntity?TIGER_II_TURRET:t34?T34_TURRET:tiger?TIGER_TURRET:churchill?CHURCHILL_TURRET:TURRET, gun=tank instanceof TigerIIEntity?TIGER_II_GUN:t34?T34_GUN:tiger?TIGER_GUN:churchill?CHURCHILL_GUN:GUN;
        if(tank instanceof L335Entity l3){root=Vec3.ZERO;turret=l3.gunPivot();gun=turret;}
        if(tank instanceof MarkVEntity mark){root=Vec3.ZERO;p=mark.transformGunLocal(motion,p);motion="hull";}
        if(tank instanceof A7VEntity a7v){root=Vec3.ZERO;p=a7v.transformGunLocal(motion,p);motion="hull";}
        if(motion.equals("roof_mg"))p=p.subtract(TigerIIEntity.ROOF_PIVOT).xRot((float)Math.toRadians(tank.getGunPitch())).add(TigerIIEntity.ROOF_PIVOT);
        if(motion.equals("gun"))p=p.subtract(gun).xRot((float)Math.toRadians(tank.getGunPitch())).add(gun);
        if(!motion.equals("hull"))p=p.subtract(turret).yRot((float)-Math.toRadians(tank.getTurretRelativeYaw())).add(turret);
        p=p.subtract(root).xRot((float)-Math.toRadians(tank.getChassisPitch()));
        double roll=Math.toRadians(tank.getChassisRoll());
        p=new Vec3(p.x*Math.cos(roll)-p.y*Math.sin(roll),p.x*Math.sin(roll)+p.y*Math.cos(roll),p.z).add(root);
        return p.yRot((float)-Math.toRadians(tank.getYRot())).add(tank.position());
    }
    private record Transform(Vec3 origin,Vec3 x,Vec3 y,Vec3 z) {
        Vec3 vector(Vec3 p) {return new Vec3(x.x*p.x+y.x*p.y+z.x*p.z,x.y*p.x+y.y*p.y+z.y*p.z,x.z*p.x+y.z*p.y+z.z*p.z);}
        Vec3 point(Vec3 p) {return vector(p).add(origin);}
    }
    private static Transform transform(M4ShermanEntity tank,String motion) {
        Vec3 origin=world(tank,Vec3.ZERO,motion);
        return new Transform(origin,world(tank,new Vec3(1,0,0),motion).subtract(origin),world(tank,new Vec3(0,1,0),motion).subtract(origin),world(tank,new Vec3(0,0,1),motion).subtract(origin));
    }
    public static List<Box> boxes(M4ShermanEntity tank) {
        Cache c=CACHE.get(tank);
        TankTrackMotion runningGear=tank instanceof TrackedTankEntity t?t.getTrackMotion():null;
        float leftDistance=tank instanceof TrackedTankEntity t?t.trackDistance(false,1):0,rightDistance=tank instanceof TrackedTankEntity t?t.trackDistance(true,1):0;
        float rearYaw=tank instanceof MarkVEntity mark?mark.rearYaw():tank instanceof A7VEntity v?v.machineGunYaw():0,rearPitch=tank instanceof MarkVEntity mark?mark.rearPitch():tank instanceof A7VEntity v?v.machineGunPitch():0;
        boolean gunsUnchanged=c!=null&&c.rearYaw==rearYaw&&c.rearPitch==rearPitch;
        boolean beltsUnchanged=c!=null&&c.leftDistance==leftDistance&&c.rightDistance==rightDistance;
        if(gunsUnchanged && beltsUnchanged && c.position.equals(tank.position()) && c.yaw==tank.getYRot() && c.turret==tank.getTurretRelativeYaw() && c.pitch==tank.getGunPitch() && c.chassis==tank.getChassisPitch() && c.roll==tank.getChassisRoll())return c.boxes;
        List<Element> elements=tank instanceof TigerIIEntity?TIGER_II_ELEMENTS:tank instanceof A7VEntity?A7V_ELEMENTS:tank instanceof MarkVEntity?MARK_ELEMENTS:tank instanceof L335Entity l3?L3_ELEMENTS.get(l3.getVehicleId()):tank.getType()==ModEntities.T34_85.get()?T34_ELEMENTS:tank.getType()==ModEntities.TIGER_H1_VAR2.get()?TIGER_ELEMENTS:tank.getType()==ModEntities.CHURCHILL_III.get()?CHURCHILL_ELEMENTS:ELEMENTS;
        List<Box> out=new ArrayList<>(elements.size());
        boolean bodyUnchanged=c!=null && c.position.equals(tank.position()) && c.yaw==tank.getYRot() && c.chassis==tank.getChassisPitch() && c.roll==tank.getChassisRoll();
        boolean turretUnchanged=gunsUnchanged && bodyUnchanged && c.turret==tank.getTurretRelativeYaw();
        Transform hull=null,turret=null,gun=null;Map<String,Transform> moving=new HashMap<>();
        for(int index=0;index<elements.size();index++) {
            Element e=elements.get(index);
            // Traverse/elevation must not rebuild thousands of stationary wheels and treads.
            if(bodyUnchanged && (runningGear==null||!runningGear.BONES.containsKey(e.motion)||beltsUnchanged) && (e.motion.equals("hull") || (turretUnchanged && (e.motion.equals("turret") || c.pitch==tank.getGunPitch())))) {
                out.add(c.boxes.get(index)); continue;
            }
            Transform pose;
            if(runningGear!=null && runningGear.BONES.containsKey(e.motion)) {
                if(hull==null)hull=transform(tank,"hull"); final Transform body=hull;
                pose=moving.computeIfAbsent(e.motion,name->{double distance=runningGear.BONES.get(name).right()?rightDistance:leftDistance;Vec3 origin=runningGear.point(name,Vec3.ZERO,distance);double angle=runningGear.pose(name,distance).angle();return new Transform(body.point(origin),body.vector(TankTrackMotion.rotate(new Vec3(1,0,0),angle)),body.vector(TankTrackMotion.rotate(new Vec3(0,1,0),angle)),body.vector(TankTrackMotion.rotate(new Vec3(0,0,1),angle)));});
            }
            else if((e.motion.equals("roof_mg") || tank instanceof MarkVEntity || tank instanceof A7VEntity) && !e.motion.equals("hull")){pose=moving.computeIfAbsent(e.motion,name->transform(tank,name));}
            else if(e.motion.equals("hull")) {if(hull==null)hull=transform(tank,"hull");pose=hull;}
            else if(e.motion.equals("turret")) {if(turret==null)turret=transform(tank,"turret");pose=turret;}
            else {if(gun==null)gun=transform(tank,"gun");pose=gun;}
            out.add(buildBox(e,pose));
        }
        var result=List.copyOf(out);
        CACHE.put(tank,new Cache(tank.position(),tank.getYRot(),tank.getTurretRelativeYaw(),tank.getGunPitch(),tank.getChassisPitch(),tank.getChassisRoll(),leftDistance,rightDistance,rearYaw,rearPitch,result));
        return result;
    }
    private static Box buildBox(Element e, Transform pose) {
            Vec3 center=pose.point(e.center);Vec3[] axes=new Vec3[3],corners=new Vec3[8];
            for(int i=0;i<3;i++)axes[i]=pose.vector(e.axes[i]).normalize();
            double minX=Double.POSITIVE_INFINITY,minY=minX,minZ=minX,maxX=Double.NEGATIVE_INFINITY,maxY=maxX,maxZ=maxX;
            for(int i=0;i<8;i++) {
                double x=center.x,y=center.y,z=center.z;
                for(int k=0;k<3;k++) {
                    double amount=((i&(1<<k))==0?-1:1)*e.half[k];
                    x+=axes[k].x*amount;y+=axes[k].y*amount;z+=axes[k].z*amount;
                }
                corners[i]=new Vec3(x,y,z);
                minX=Math.min(minX,x);minY=Math.min(minY,y);minZ=Math.min(minZ,z);
                maxX=Math.max(maxX,x);maxY=Math.max(maxY,y);maxZ=Math.max(maxZ,z);
            }
            return new Box(e,center,axes,corners,new AABB(minX,minY,minZ,maxX,maxY,maxZ));
    }

    // Editor-only references never enter solid collision, armor or normal debug rendering.
    public static List<Box> internalBoxes(M4ShermanEntity tank) {
        var id=net.minecraftforge.registries.ForgeRegistries.ENTITY_TYPES.getKey(tank.getType());
        if(id==null || !id.getNamespace().equals("arms_and_armistice"))return List.of();
        List<Element> refs=INTERNAL.computeIfAbsent(id.getPath(),name->{
            String file=name+"_internal";
            return PanzerIVHitboxes.class.getResource("/assets/arms_and_armistice/hitboxes/"+file+".json")==null
                ? List.of() : load(file);
        });
        if(refs.isEmpty())return List.of();
        Map<String,Transform> poses=new HashMap<>();
        List<Box> result=new ArrayList<>(refs.size());
        for(Element e:refs)result.add(buildBox(e,poses.computeIfAbsent(e.motion(),m->transform(tank,m))));
        return result;
    }

    public static Optional<Hit> trace(M4ShermanEntity tank,Vec3 start,Vec3 end) {
        return traceBoxes(boxes(tank),start,end);
    }

    public static Optional<Hit> traceBoxes(List<Box> candidates,Vec3 start,Vec3 end) {
        Vec3 delta=end.subtract(start);Hit nearest=null;double best=Double.POSITIVE_INFINITY;
        for(Box box:candidates) {
            if(!box.bounds.contains(start) && box.bounds.clip(start,end).isEmpty())continue;
            Vec3 offset=start.subtract(box.center),normal=delta.normalize().scale(-1);double enter=0,exit=1;
            boolean misses=false;
            for(int i=0;i<3;i++) {
                double origin=offset.dot(box.axes[i]),speed=delta.dot(box.axes[i]),h=box.element.half[i];
                if(Math.abs(speed)<1e-10) {if(Math.abs(origin)>h){misses=true;break;}continue;}
                double a=(-h-origin)/speed,b=(h-origin)/speed;
                Vec3 n=box.axes[i].scale(speed>0?-1:1);
                if(a>b){double swap=a;a=b;b=swap;}
                if(a>enter){enter=a;normal=n;}
                exit=Math.min(exit,b);if(enter>exit){misses=true;break;}
            }
            if(!misses && enter<=1 && exit>=0 && enter<best) {best=enter;nearest=new Hit(start.add(delta.scale(enter)),normal,box.element);}
        }
        return Optional.ofNullable(nearest);
    }
    public static boolean contains(M4ShermanEntity tank,M4ShermanEntity.HitboxPart part,Vec3 point) {
        for(Box box:boxes(tank))if(box.element.part==part && box.bounds.contains(point)) {
            Vec3 offset=point.subtract(box.center);boolean inside=true;
            for(int i=0;i<3;i++)if(Math.abs(offset.dot(box.axes[i]))>box.element.half[i]){inside=false;break;}
            if(inside)return true;
        }
        return false;
    }
}
