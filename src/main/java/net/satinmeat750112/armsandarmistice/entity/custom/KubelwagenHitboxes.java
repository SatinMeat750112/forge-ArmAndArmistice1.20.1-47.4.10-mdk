package net.satinmeat750112.armsandarmistice.entity.custom;

import java.util.Optional;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/** Model-local component boxes, rotated with the chassis like tank component hitboxes. */
public final class KubelwagenHitboxes {
    public enum Part {
        HULL(new AABB(-1.03,.16,-2.35,1.03,.82,2.38)),
        FRONT_BODY(new AABB(-1.03,.82,.65,1.03,1.25,2.20)),
        ENGINE(new AABB(-1.03,.82,-2.35,1.03,1.24,-1.05)),
        LEFT_SIDE(new AABB(-1.03,.82,-1.05,-.88,1.20,.65)),
        RIGHT_SIDE(new AABB(.88,.82,-1.05,1.03,1.20,.65)),
        WINDSHIELD(new AABB(-.875,1.3615,.7808,.875,1.9716,1.0526)),
        FRONT_LEFT_WHEEL(new AABB(-1.18,0,1.372,-.6716,.9748,2.3468)),
        FRONT_RIGHT_WHEEL(new AABB(.6716,0,1.372,1.18,.9748,2.3468)),
        REAR_LEFT_WHEEL(new AABB(-1.18,0,-2.003,-.6716,.9748,-1.0282)),
        REAR_RIGHT_WHEEL(new AABB(.6716,0,-2.003,1.18,.9748,-1.0282));
        public final AABB box;
        Part(AABB box){this.box=box;}
    }
    public record Hit(Part part,Vec3 point,Vec3 normal,int face) {}
    public static Vec3 toWorld(KubelwagenEntity car,Vec3 point) {
        return point.yRot((float)Math.toRadians(-car.getYRot())).add(car.position());
    }
    public static Vec3[] corners(KubelwagenEntity car,Part part) {
        Vec3[] corners=new Vec3[8];int i=0;AABB box=car.componentBox(part);
        for(double x:new double[]{box.minX,box.maxX})for(double y:new double[]{box.minY,box.maxY})for(double z:new double[]{box.minZ,box.maxZ})
            corners[i++]=toWorld(car,new Vec3(x,y,z));
        return corners;
    }
    public static AABB bounds(KubelwagenEntity car) {
        AABB result=null;
        for(Part part:Part.values())for(Vec3 p:corners(car,part)) {
            AABB point=new AABB(p,p);result=result==null?point:result.minmax(point);
        }
        // Entity.move derives its origin from the bottom of its collision envelope.
        double halfX=Math.max(car.getX()-result.minX,result.maxX-car.getX());
        double halfZ=Math.max(car.getZ()-result.minZ,result.maxZ-car.getZ());
        return new AABB(car.getX()-halfX,car.getY(),car.getZ()-halfZ,car.getX()+halfX,result.maxY,car.getZ()+halfZ);
    }
    public static Optional<Hit> trace(KubelwagenEntity car,Vec3 start,Vec3 end) {
        float yaw=(float)Math.toRadians(car.getYRot());
        Vec3 a=start.subtract(car.position()).yRot(yaw),b=end.subtract(car.position()).yRot(yaw);
        Hit nearest=null;double distance=Double.MAX_VALUE;
        for(Part part:Part.values()) {
            AABB box=car.componentBox(part);
            var clipped=box.clip(a,b);
            if(clipped.isEmpty()&&!box.contains(a))continue;
            Vec3 p=clipped.orElse(a);double d=p.distanceToSqr(a);if(d>=distance)continue;
            double[] distances={Math.abs(p.z-box.maxZ),Math.abs(p.z-box.minZ),Math.abs(p.x-box.maxX),Math.abs(p.x-box.minX),Math.abs(p.y-box.maxY),Math.abs(p.y-box.minY)};
            int face=0;for(int i=1;i<6;i++)if(distances[i]<distances[face])face=i;
            Vec3 normal=switch(face){case 0->new Vec3(0,0,1);case 1->new Vec3(0,0,-1);case 2->new Vec3(1,0,0);case 3->new Vec3(-1,0,0);case 4->new Vec3(0,1,0);default->new Vec3(0,-1,0);};
            nearest=new Hit(part,toWorld(car,p),normal.yRot(-yaw),face);distance=d;
        }
        return Optional.ofNullable(nearest);
    }
}
