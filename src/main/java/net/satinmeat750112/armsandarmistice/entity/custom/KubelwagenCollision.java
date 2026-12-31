package net.satinmeat750112.armsandarmistice.entity.custom;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/** Swept oriented-box collision. The enclosing entity AABB is used only to find candidates. */
public final class KubelwagenCollision {
    private record Box(Vec3 center,Vec3 half,Vec3 x,Vec3 y,Vec3 z) {
        Box move(Vec3 delta){return new Box(center.add(delta),half,x,y,z);}
        double radius(Vec3 axis){return half.x*Math.abs(x.dot(axis))+half.y*Math.abs(y.dot(axis))+half.z*Math.abs(z.dot(axis));}
    }
    private static final Vec3 X=new Vec3(1,0,0),Y=new Vec3(0,1,0),Z=new Vec3(0,0,1);
    private static Box axisBox(AABB b){return new Box(b.getCenter(),new Vec3(b.getXsize()/2,b.getYsize()/2,b.getZsize()/2),X,Y,Z);}
    private record ShipBoxes(List<AABB> source,Vec3 position,float yaw,float pitch,float roll,List<Box> boxes) {}
    private static final java.util.Map<net.satinmeat750112.armsandarmistice.ship.BuiltShipEntity,ShipBoxes> SHIP_BOXES=java.util.Collections.synchronizedMap(new java.util.WeakHashMap<>());
    private record TankBoxes(List<PanzerIVHitboxes.Box> source,List<Box> boxes) {}
    private static final java.util.Map<M4ShermanEntity,TankBoxes> TANK_BOXES=java.util.Collections.synchronizedMap(new java.util.WeakHashMap<>());
    private record CarBoxes(Vec3 position,float yaw,List<Box> boxes) {}
    private static final java.util.Map<KubelwagenEntity,CarBoxes> CAR_BOXES=java.util.Collections.synchronizedMap(new java.util.WeakHashMap<>());
    private static List<Box> boxes(Entity entity) {
        if(entity instanceof net.satinmeat750112.armsandarmistice.ship.BuiltShipEntity ship) {
            var source=ship.localBoxes();var cached=SHIP_BOXES.get(ship);
            if(cached!=null&&cached.source==source&&cached.position.equals(ship.position())&&cached.yaw==ship.getYRot()&&cached.pitch==ship.sinkPitch()&&cached.roll==ship.sinkRoll())return cached.boxes;
            List<Box> result=new ArrayList<>();float yaw=(float)-Math.toRadians(ship.getYRot());Vec3 x=ship.rotateLocal(X),y=ship.rotateLocal(Y),z=ship.rotateLocal(Z);
            for(AABB b:source)result.add(new Box(ship.localToWorld(b.getCenter()),new Vec3(b.getXsize()/2,b.getYsize()/2,b.getZsize()/2),x,y,z));
            var boxes=List.copyOf(result);SHIP_BOXES.put(ship,new ShipBoxes(source,ship.position(),ship.getYRot(),ship.sinkPitch(),ship.sinkRoll(),boxes));return boxes;
        }
        if(entity instanceof M4ShermanEntity tank && PanzerIVHitboxes.applies(tank)) {
            var source=PanzerIVHitboxes.boxes(tank);var cached=TANK_BOXES.get(tank);
            if(cached!=null&&cached.source==source)return cached.boxes;
            List<Box> result=new ArrayList<>(source.size());
            for(var b:source) {
                double[] h=b.element().half();Vec3[] a=b.axes();
                result.add(new Box(b.center(),new Vec3(h[0],h[1],h[2]),a[0],a[1],a[2]));
            }
            var resultBoxes=List.copyOf(result);TANK_BOXES.put(tank,new TankBoxes(source,resultBoxes));return resultBoxes;
        }
        if(!(entity instanceof KubelwagenEntity car))return List.of(axisBox(entity.getBoundingBox()));
        var cached=CAR_BOXES.get(car);if(cached!=null&&cached.position.equals(car.position())&&cached.yaw==car.getYRot())return cached.boxes;
        List<Box> result=new ArrayList<>();float yaw=(float)Math.toRadians(-car.getYRot());
        Vec3 x=X.yRot(yaw),y=Y,z=Z.yRot(yaw);
        for(var part:KubelwagenHitboxes.Part.values()) {
            AABB b=car.componentBox(part);
            result.add(new Box(KubelwagenHitboxes.toWorld(car,b.getCenter()),new Vec3(b.getXsize()/2,b.getYsize()/2,b.getZsize()/2),x,y,z));
        }
        var resultBoxes=List.copyOf(result);CAR_BOXES.put(car,new CarBoxes(car.position(),car.getYRot(),resultBoxes));return resultBoxes;
    }
    // EntitySectionStorage only expands ordinary lookups by two blocks horizontally.
    // Long vehicles can extend beyond the sections visited for someone at the rear bed.
    private static final double VEHICLE_SEARCH_MARGIN = 8D;
    private static boolean fitted(Entity e) {return e instanceof KubelwagenEntity || e instanceof net.satinmeat750112.armsandarmistice.ship.BuiltShipEntity || PanzerIVHitboxes.applies(e);}
    private static boolean eligible(Entity mover,Entity other) {
        if(net.satinmeat750112.armsandarmistice.ship.ShipDeckTransport.ignores(other) || other==mover || !other.isAlive() || other.isRemoved() || other.isSpectator())return false;
        if(mover!=null && (mover.getRootVehicle()==other.getRootVehicle() || (fitted(other) && mover instanceof net.minecraft.world.entity.projectile.Projectile)))return false;
        return fitted(other) || (mover==null?other.canBeCollidedWith():mover.canCollideWith(other));
    }
    public static boolean applies(Entity mover,Vec3 delta) {
        if(mover instanceof net.minecraft.world.entity.projectile.Projectile || mover.isSpectator())return false;
        return mover instanceof KubelwagenEntity || net.satinmeat750112.armsandarmistice.ship.BuiltShipEntity.nearby(mover.level(),mover.getBoundingBox().expandTowards(delta).inflate(mover.getStepHeight()+.01)).stream().anyMatch(ship->eligible(mover,ship)) || !mover.level().getEntities(mover,
                mover.getBoundingBox().expandTowards(delta).inflate(mover.getStepHeight()+.01+VEHICLE_SEARCH_MARGIN),
                other->fitted(other) && eligible(mover,other)).isEmpty();
    }
    public static Vec3 collide(Entity mover,Vec3 requested) {
        if(requested.lengthSqr()==0)return requested;
        double step=mover.getStepHeight();
        AABB search=mover.getBoundingBox().expandTowards(requested).inflate(step+.01);
        List<Box> obstacles=new ArrayList<>();
        for(var shape:mover.level().getBlockCollisions(mover,search))for(AABB b:shape.toAabbs())obstacles.add(axisBox(b));
        for(Entity other:mover.level().getEntities(mover,search,e->!fitted(e) && eligible(mover,e)))obstacles.addAll(boxes(other));
        for(Entity vehicle:mover.level().getEntities(mover,search.inflate(VEHICLE_SEARCH_MARGIN),
                other->fitted(other) && !(other instanceof net.satinmeat750112.armsandarmistice.ship.BuiltShipEntity) && eligible(mover,other))) {
            // Reject distant elements before the more expensive swept oriented-box checks.
            for(Box box:boxes(vehicle))if(bounds(box).intersects(search))obstacles.add(box);
        }
        for(var ship:net.satinmeat750112.armsandarmistice.ship.BuiltShipEntity.nearby(mover.level(),search))
            if(eligible(mover,ship))for(Box box:boxes(ship))if(bounds(box).intersects(search))obstacles.add(box);
        var border=mover.level().getWorldBorder();
        if(border.isInsideCloseToBorder(mover,search))for(AABB b:border.getCollisionShape().toAabbs())obstacles.add(axisBox(b));
        // Retain the tank terrain footprint; its elements are solid obstacles to other movers.
        List<Box> moving=PanzerIVHitboxes.applies(mover)?List.of(axisBox(mover.getBoundingBox())):boxes(mover);
        Vec3 result=resolve(moving,obstacles,requested,Vec3.ZERO);
        boolean grounded=mover.onGround() || requested.y<0 && result.y!=requested.y;
        if(step>0 && grounded && (result.x!=requested.x || result.z!=requested.z)) {
            Vec3 up=resolve(moving,obstacles,new Vec3(0,step,0),Vec3.ZERO);
            Vec3 across=resolve(moving,obstacles,new Vec3(requested.x,0,requested.z),up);
            if(across.horizontalDistanceSqr()>result.horizontalDistanceSqr()) {
                Vec3 offset=up.add(across);
                Vec3 down=resolve(moving,obstacles,new Vec3(0,requested.y-up.y,0),offset);
                return offset.add(down);
            }
        }
        return result;
    }
    /** Vanilla support/anti-clipping queries must not treat the broad-phase envelope as solid. */
    public static List<net.minecraft.world.phys.shapes.VoxelShape> entityCollisionShapes(
            net.minecraft.world.level.EntityGetter level,Entity mover,AABB query) {
        if(query.getSize()<1E-7)return List.of();
        var result=new ArrayList<net.minecraft.world.phys.shapes.VoxelShape>();
        java.util.function.Predicate<Entity> eligible=e->eligible(mover,e);
        for(Entity other:level.getEntities(mover,query.inflate(1E-7),
                e->!fitted(e) && eligible.test(e)))
            result.add(net.minecraft.world.phys.shapes.Shapes.create(other.getBoundingBox()));
        Box probe=axisBox(query);
        var vehicles=new java.util.HashSet<Entity>(level.getEntities(mover,query.inflate(VEHICLE_SEARCH_MARGIN),other->fitted(other) && eligible.test(other)));
        for(var ship:net.satinmeat750112.armsandarmistice.ship.BuiltShipEntity.nearby(level,query))if(eligible.test(ship))vehicles.add(ship);
        for(Entity vehicle:vehicles) {
            for(Box part:boxes(vehicle)) {
                if(!overlaps(probe,part))continue;
                // Clip to the queried region after exact oriented overlap testing. Empty space
                // inside the enclosing entity box never produces a collision shape.
                double rx=part.radius(X),ry=part.radius(Y),rz=part.radius(Z);
                AABB bounds=new AABB(part.center.x-rx,part.center.y-ry,part.center.z-rz,
                        part.center.x+rx,part.center.y+ry,part.center.z+rz);
                result.add(net.minecraft.world.phys.shapes.Shapes.create(bounds.intersect(query)));
            }
        }
        return result;
    }
    private static AABB bounds(Box b) {
        double x=b.radius(X),y=b.radius(Y),z=b.radius(Z);
        return new AABB(b.center.x-x,b.center.y-y,b.center.z-z,b.center.x+x,b.center.y+y,b.center.z+z);
    }
    /** Full 15-axis SAT handles tilted plates, not just yaw-oriented vehicle boxes. */
    private static List<Vec3> axes(Box a,Box b) {
        Vec3[] aa={a.x,a.y,a.z},bb={b.x,b.y,b.z};
        List<Vec3> axes=new ArrayList<>(15);
        java.util.Collections.addAll(axes,aa);java.util.Collections.addAll(axes,bb);
        for(Vec3 x:aa)for(Vec3 y:bb) {
            Vec3 cross=x.cross(y);
            if(cross.lengthSqr()>1E-12)axes.add(cross.normalize());
        }
        return axes;
    }
    private static boolean overlaps(Box a,Box b) {
        Vec3 separation=b.center.subtract(a.center);
        // Conservative world-axis broad phase before allocating the full SAT axes.
        if(Math.abs(separation.x)>a.radius(X)+b.radius(X)
            ||Math.abs(separation.y)>a.radius(Y)+b.radius(Y)
            ||Math.abs(separation.z)>a.radius(Z)+b.radius(Z))return false;
        for(Vec3 axis:axes(a,b))
            if(Math.abs(separation.dot(axis))>=a.radius(axis)+b.radius(axis)-1E-8)return false;
        return true;
    }
    private static Vec3 resolve(List<Box> moving,List<Box> obstacles,Vec3 requested,Vec3 initial) {
        Vec3 offset=initial;
        double y=axis(moving,obstacles,offset,Y,requested.y);offset=offset.add(0,y,0);
        double x,z;
        if(Math.abs(requested.x)<Math.abs(requested.z)) {
            z=axis(moving,obstacles,offset,Z,requested.z);offset=offset.add(0,0,z);
            x=axis(moving,obstacles,offset,X,requested.x);
        } else {
            x=axis(moving,obstacles,offset,X,requested.x);offset=offset.add(x,0,0);
            z=axis(moving,obstacles,offset,Z,requested.z);
        }
        return new Vec3(x,y,z);
    }
    private static double axis(List<Box> moving,List<Box> obstacles,Vec3 offset,Vec3 direction,double amount) {
        if(Math.abs(amount)<1E-9)return 0;
        double fraction=1;Vec3 velocity=direction.scale(amount);
        for(Box source:moving) {
            Box a=source.move(offset);
            for(Box b:obstacles)fraction=Math.min(fraction,contact(a,b,velocity));
        }
        return amount*fraction;
    }
    private static double contact(Box a,Box b,Vec3 velocity) {
        // Conservative swept AABB rejection before allocating the 15 SAT axes.
        Vec3 delta=b.center.subtract(a.center);
        double rx=a.radius(X)+b.radius(X),ry=a.radius(Y)+b.radius(Y),rz=a.radius(Z)+b.radius(Z);
        if(delta.x < Math.min(0,velocity.x)-rx-1E-8 || delta.x > Math.max(0,velocity.x)+rx+1E-8
          || delta.y < Math.min(0,velocity.y)-ry-1E-8 || delta.y > Math.max(0,velocity.y)+ry+1E-8
          || delta.z < Math.min(0,velocity.z)-rz-1E-8 || delta.z > Math.max(0,velocity.z)+rz+1E-8)return 1;
        double entry=Double.NEGATIVE_INFINITY,exit=Double.POSITIVE_INFINITY;
        Vec3 separation=b.center.subtract(a.center);
        for(Vec3 axis:axes(a,b)) {
            double center=separation.dot(axis),radius=a.radius(axis)+b.radius(axis),speed=velocity.dot(axis);
            if(Math.abs(speed)<1E-10) {
                // Touching a ground plane must not block horizontal movement.
                if(Math.abs(center)>=radius-1E-8)return 1;
                continue;
            }
            double first=(center-radius)/speed,last=(center+radius)/speed;
            if(first>last){double temp=first;first=last;last=temp;}
            entry=Math.max(entry,first);exit=Math.min(exit,last);
            if(entry>exit)return 1;
        }
        // Existing overlaps may be exited rather than trapping an entity forever.
        if(entry< -1E-7 || exit<0 || entry>1)return 1;
        return Math.max(0,entry);
    }
}
