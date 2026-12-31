package net.satinmeat750112.armsandarmistice.armor;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.satinmeat750112.armsandarmistice.sound.VehicleHitSounds;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.*;
import net.minecraftforge.registries.ForgeRegistries;
import net.satinmeat750112.armsandarmistice.entity.custom.M4ShermanEntity;
import net.satinmeat750112.armsandarmistice.entity.custom.PolishWz37Entity;
import net.satinmeat750112.armsandarmistice.projectile.*;

/** Shared server-authoritative armor service. Register a profile for future vehicle types. */
public final class ArmorSystem {
    private static final Map<ResourceLocation, ArmorProfile> PROFILES = new ConcurrentHashMap<>();
    public enum Outcome { PENETRATED, STOPPED, RICOCHET }
    public record Result(Outcome outcome, double penetration, double effectiveArmor, double angle) {}
    private record Contact(Vec3 point, Vec3 normal, boolean turret, int face,double thickness,M4ShermanEntity.HitboxPart part) {
        Contact(Vec3 point,Vec3 normal,boolean turret,int face) {this(point,normal,turret,face,-1,null);}
    }

    static {
        // Representative variants and gameplay assumptions are documented in tools/ARMOR_AND_PANZER_IV.md.
        tank("m4_sherman", 51,38,38,19,13,56,76,51,51, 1.45,0.35,1.9,-3.2,2.5, 1.0,1.9,3.0,-1.6,0.9);
        tank("panzer_iv_f2",50,30,20,10,10,10,50,30,30, 1.70,0.25,1.95,-3.2,3.2, 1.05,1.95,3.10,-1.0,1.4);
        tank("tiger_ii",150,80,80,40,25,20,185,80,80, 1.8,.3,2,-3.5,3.5, 1.3,2,3.3,-1.6,1.6);
        geometry("tiger_ii",new AABB(-1.8,.07,-3.55,1.8,2.1,3.55),new AABB(-1.3,2,-1.6,1.3,3.3,1.6),new Vec3(0,.486,.461),new Vec3(.099,2.278,-.023));
        tank("tiger_h1_var2",100,80,80,25,25,9,100,80,80, 1.9,0.3,2.0,-3.5,3.5, 1.2,2,3.2,-1.4,1.4);
        tank("t34_85",45,45,45,20,20,60,90,75,52, 1.6,0.3,1.8,-3.3,3.3, 1.1,1.8,3,-1.3,1.3);
        register(id("mark_v"), new ArmorProfile(16,12,8,6,6,0,12,12,12,new AABB(-2.92,0,-5.84,2.92,2.87,6.03),null));
        geometry("mark_v",new AABB(-2.92,0,-5.84,2.92,2.87,6.03),null,Vec3.ZERO,Vec3.ZERO);
        register(id("a7v"),new ArmorProfile(30,15,20,6,6,0,30,15,20,new AABB(-1.515,0,-3.72,1.515,3.24,3.72),null));
        geometry("a7v",new AABB(-1.515,0,-3.72,1.515,3.24,3.72),null,Vec3.ZERO,Vec3.ZERO);
        tank("t34_57",45,40,40,20,20,60,45,45,45, 1.6,0.3,1.8,-3.3,3.3, 1.0,1.8,2.7,-1.2,1.2);
        tank("sdkfz_234",30,8,10,8,5,30,30,8,10, 1.5,0.4,1.6,-3.1,3.1, .9,1.6,2.5,-1,1);
        register(id("stug_iii_g"), new ArmorProfile(80,30,50,11,16,10,80,30,30,new AABB(-1.475,0,-2.8,1.475,1.95,2.55),null));
        tank("churchill_iii",89,76,50,19,16,10,89,76,76,2.194275135,0.0,1.8364394976,-4.3480405752,4.3480405752,1.1477746859999998,1.485355476,2.5656140039999995,-1.3638263916,1.485355476);
        tank("matilda_ii",78,70,55,20,20,10,75,75,75, 1.295,0,1.45,-2.8,2.8, .8,1.4,2.2,-.7,1.3);
        register(id("l3_35"), new ArmorProfile(14,8,8,6,6,10,14,8,8,new AABB(-.7,0,-1.52,.7,1.1,1.52),null));
        register(id("l3_33"), new ArmorProfile(14,8,8,6,6,10,14,8,8,new AABB(-.7,0,-1.52,.7,1.1,1.52),null));
        register(id("l3_33_flamethrower"), new ArmorProfile(14,8,8,6,6,10,14,8,8,new AABB(-.7,0,-1.52,.7,1.1,1.52),null));
        tank("t26",15,15,15,6,6,10,15,15,15, 1.22,0,1.45,-2.45,2.4, .8,1.4,2.2,-.7,1.3);
        tank("m3_stuart",38,25,25,13,10,15,38,25,25, 1.12,0,1.45,-2.2,2.2, .8,1.4,2.2,-.7,1.3);
        tank("kv2",75,75,70,30,30,20,75,75,75, 1.66,0,1.9,-3.52,3.4, 1.15,1.8,3.34,-1.3,1.65);
        register(id("flak_88"),new ArmorProfile(0,0,0,0,0,0,0,0,0,new AABB(-.4,0,-.4,.4,1.05,.4),new AABB(-.9,.73,-.36,.32,1.88,1.22)));
        tank("panther_g",80,50,40,16,16,55,100,45,45, 1.635,0,1.9,-3.4,3.3, 1.1,1.45,2.85,-1.34,.95);
        tank("char_b1",60,55,50,25,20,15,56,46,46, 1.25,0,1.65,-3.1,3.1, .8,1.5,2.5,-.1,1.6);
        tank("panzer_2c",14.5,14.5,14.5,10,5,10,14.5,14.5,14.5, 1.4,.25,1.5,-2.5,2.5, .8,1.5,2.4,-1,1);
        register(id("sdkfz_751"),new ArmorProfile(14.5,8,8,0,6,20,0,0,0,new AABB(-1.5,0,-3,1.5,2.5,4.5),null));
        register(id("zis5"),new ArmorProfile(0,0,0,0,0,0,0,0,0,new AABB(-1.73,0,-4.215,1.73,4.26,4.215),null));
        register(id("kubelwagen"),new ArmorProfile(0,0,0,0,0,0,0,0,0,new AABB(-1.1875,0,-2.444,1.1875,1.98,2.444),null));
        register(id("polish_wz_37"),new ArmorProfile(5,0,0,0,0,0,0,0,0,new AABB(-1.1,0,-1.2,1.1,1.65,1.2),null));
        // Collision envelopes fitted to the installed meshes (99% of solid cube volume).
        geometry("m4_sherman",new AABB(-1.3664,0.0692,-3.1117,1.3795,2.0272,2.31),new AABB(-1.1511,1.6257,-1.1498,1.102,2.8487,1.0482),new Vec3(0.0065375,0.32185875,1.63431),new Vec3(-0.02451562,1.84701812,-0.01733938));
        geometry("tiger_h1_var2",new AABB(-1.8998,.0662,-3.4498,1.8449,2.0438,3.6151),new AABB(-1.3475,1.9057,-1.2787,1.304,3.1834,1.4834),Vec3.ZERO,new Vec3(-.2937/16,28.73192/16,4.222949991/16));
        geometry("t34_85",new AABB(-1.55878728,0.28069953,-3.24761411,1.55878728,1.83730986,3.33960535),new AABB(-1.06819418,1.3713059,-0.37446254,1.06819418,4.03714965,2.29379677),new Vec3(0.0,0.1171184,2.47089905),new Vec3(0.0,1.9071184,0.96058655));
        geometry("t34_57",new AABB(-1.7625,.0309,-3.4665,1.7625,1.9374,3.4665),new AABB(-1.1228,1.5684,-.4681,1.1228,2.5622,2.3787),Vec3.ZERO,new Vec3(0,2.1309375,1.119725));
        geometry("sdkfz_234",new AABB(-1.4973,0.0839,-3.9196,1.3771,1.7264,2.5908),new AABB(-1.0239,1.5686,-1.0449,0.9037,2.4058,1.2203),new Vec3(-0.0601,-0.31283312,-1.12651188),new Vec3(-0.1681625,-0.31283312,0.05386312));
        geometry("panzer_2c",new AABB(-1.7153,0.0004,-1.6299,0.7193,1.8829,2.7451),new AABB(-1.081,1.1311,0.3432,0.3346,1.8471,1.7618),new Vec3(1.90282125,0.35305313,-1.09903125),new Vec3(4.57386188,1.58724,0.95176063));
        geometry("sdkfz_751",new AABB(-1.9639,0.0118,-4.7274,1.1561,1.9814,2.7846),null,new Vec3(0.0,0.0,0.0),new Vec3(0.0,0.0,0.0));
        geometry("kubelwagen",new AABB(-1.18,0.0918,-2.4382,1.18,1.5999,2.3823),null,new Vec3(0.0,0.0,0.0),new Vec3(0.0,0.0,0.0));
        geometry("polish_wz_37",new AABB(-0.8649,-0.0711,-1.904,0.9351,1.4337,2.4443),null,new Vec3(0.0,0.0,0.0),new Vec3(0.0,0.0,0.0));
        geometry("panzer_iv_f2",new AABB(-1.763,0.0092,-3.159,1.763,1.716,3.0967),new AABB(-1.108,1.4661,-1.9276,1.108,2.8331,1.0979),new Vec3(-0.0,0.17583992,0.259375),new Vec3(-0.0,1.78833992,-0.063125));
    }
    private ArmorSystem() {}
    private static void geometry(String name,AABB hull,AABB turret,Vec3 hullPivot,Vec3 turretPivot) {
        ArmorProfile profile=PROFILES.get(id(name));
        register(id(name),profile.withGeometry(hull,turret,hullPivot,turretPivot));
    }
    private static ResourceLocation id(String path) { return new ResourceLocation("arms_and_armistice",path); }
    public static void register(ResourceLocation type, ArmorProfile profile) {
        PROFILES.put(java.util.Objects.requireNonNull(type),java.util.Objects.requireNonNull(profile));
    }
    public static ArmorProfile profile(Entity target) {
        ArmorProfile profile=PROFILES.get(ForgeRegistries.ENTITY_TYPES.getKey(target.getType()));
        return profile==null && target instanceof M4ShermanEntity ? PROFILES.get(id("m4_sherman")) : profile;
    }
    public static boolean hasArmor(Entity target) { return profile(target) != null; }
    private static void tank(String id,double f,double s,double r,double roof,double belly,double slope,
            double tf,double ts,double tr,double hw,double lo,double hi,double back,double front,
            double tw,double tl,double th,double tb,double tfront) {
        register(id(id),new ArmorProfile(f,s,r,roof,belly,slope,tf,ts,tr,
                new AABB(-hw,lo,back,hw,hi,front),new AABB(-tw,tl,tb,tw,th,tfront)));
    }
    private static float yaw(Entity target, boolean turret) {
        if (turret && target instanceof M4ShermanEntity tank) return tank.getTurretYaw();
        if (target instanceof PolishWz37Entity gun) return gun.getCarriageYaw();
        return target.getYRot();
    }
    private static Vec3 local(Entity target,Vec3 point,boolean turret) {
        Vec3 p=point.subtract(target.position()).yRot((float)Math.toRadians(yaw(target,false)));
        if(target instanceof M4ShermanEntity tank) {
            ArmorProfile profile=profile(target);
            p=p.subtract(profile.hullPivot());
            double roll=-Math.toRadians(tank.getChassisRoll());
            p=new Vec3(p.x*Math.cos(roll)-p.y*Math.sin(roll),p.x*Math.sin(roll)+p.y*Math.cos(roll),p.z)
                    .xRot((float)Math.toRadians(tank.getChassisPitch())).add(profile.hullPivot());
            if(turret)p=p.subtract(profile.turretPivot()).yRot((float)Math.toRadians(tank.getTurretRelativeYaw())).add(profile.turretPivot());
        }
        return p;
    }
    private static Vec3 world(Entity target,Vec3 point,boolean turret) {
        if(target instanceof M4ShermanEntity tank) {
            ArmorProfile profile=profile(target);
            if(turret)point=point.subtract(profile.turretPivot()).yRot((float)-Math.toRadians(tank.getTurretRelativeYaw())).add(profile.turretPivot());
            point=point.subtract(profile.hullPivot()).xRot((float)-Math.toRadians(tank.getChassisPitch()));
            double roll=Math.toRadians(tank.getChassisRoll());
            point=new Vec3(point.x*Math.cos(roll)-point.y*Math.sin(roll),
                    point.x*Math.sin(roll)+point.y*Math.cos(roll),point.z).add(profile.hullPivot());
        }
        return point.yRot((float)-Math.toRadians(yaw(target,false))).add(target.position());
    }
    private static Vec3 vectorToWorld(Entity target,Vec3 point,boolean turret) {
        if(target instanceof M4ShermanEntity tank) {
            if(turret)point=point.yRot((float)-Math.toRadians(tank.getTurretRelativeYaw()));
            point=point.xRot((float)-Math.toRadians(tank.getChassisPitch()));
            double roll=Math.toRadians(tank.getChassisRoll());
            point=new Vec3(point.x*Math.cos(roll)-point.y*Math.sin(roll),
                    point.x*Math.sin(roll)+point.y*Math.cos(roll),point.z);
        }
        return point.yRot((float)-Math.toRadians(yaw(target,false)));
    }
    private static int face(AABB box,Vec3 p) {
        double[] d={Math.abs(p.z-box.maxZ),Math.abs(p.z-box.minZ),Math.abs(p.x-box.maxX),
                Math.abs(p.x-box.minX),Math.abs(p.y-box.maxY),Math.abs(p.y-box.minY)};
        int nearest=0;for(int i=1;i<d.length;i++)if(d[i]<d[nearest])nearest=i;return nearest;
    }
    private static Vec3 normal(int face,double slope) {
        return switch(face) {
            case 0 -> new Vec3(0,Math.sin(Math.toRadians(slope)),Math.cos(Math.toRadians(slope)));
            case 1 -> new Vec3(0,0,-1); case 2 -> new Vec3(1,0,0);
            case 3 -> new Vec3(-1,0,0); case 4 -> new Vec3(0,1,0); default -> new Vec3(0,-1,0);
        };
    }
    private static Contact contact(Entity target, ArmorProfile profile,Vec3 start,Vec3 end,boolean turret) {
        AABB box=turret?profile.turret():profile.hull(); if(box==null)return null;
        Vec3 a=local(target,start,turret),b=local(target,end,turret);
        var point=box.clip(a,b);
        if(point.isEmpty() && !box.contains(a))return null;
        Vec3 p=point.orElse(a); int face=face(box,p);
        Vec3 n=vectorToWorld(target,normal(face,turret?0:profile.frontSlope()),turret);
        return new Contact(world(target,p,turret),n,turret,face);
    }
    private static Contact firstContact(Entity target,Vec3 start,Vec3 end) {
        if(target instanceof M4ShermanEntity tank && net.satinmeat750112.armsandarmistice.entity.custom.PanzerIVHitboxes.applies(tank))
            return net.satinmeat750112.armsandarmistice.entity.custom.PanzerIVHitboxes.trace(tank,start,end)
                .map(hit->new Contact(hit.point(),hit.normal(),!hit.element().motion().equals("hull"),-1,hit.element().mm(),hit.element().part())).orElse(null);
        if(target instanceof net.satinmeat750112.armsandarmistice.entity.custom.KubelwagenEntity car)
            return net.satinmeat750112.armsandarmistice.entity.custom.KubelwagenHitboxes.trace(car,start,end)
                    .map(hit->new Contact(hit.point(),hit.normal(),false,hit.face())).orElse(null);
        ArmorProfile p=profile(target);if(p==null)return null;
        Contact h=contact(target,p,start,end,false),t=contact(target,p,start,end,true);
        if(h==null)return t;if(t==null)return h;
        return start.distanceToSqr(h.point())<=start.distanceToSqr(t.point())?h:t;
    }
    /** The broad phase is expanded because several vehicle meshes exceed vanilla entity dimensions. */
    public static EntityHitResult trace(Level level,Entity owner,Vec3 start,Vec3 end) {
        EntityHitResult nearest=null;double distance=start.distanceToSqr(end);
        for(Entity target:level.getEntities(owner,new AABB(start,end).inflate(8),e->hasArmor(e)&&e.isAlive()
                && !e.isSpectator() && (owner==null||e.getRootVehicle()!=owner.getRootVehicle()))) {
            Contact c=firstContact(target,start,end);if(c==null)continue;
            double d=start.distanceToSqr(c.point());
            if(d<=distance){distance=d;nearest=new EntityHitResult(target,c.point());}
        }
        return nearest;
    }
    public static Result resolve(BallisticProfile ammo,double thickness,Vec3 direction,Vec3 normal,double distance) {
        double cosine=Math.max(0,Math.min(1,-direction.normalize().dot(normal.normalize())));
        double angle=Math.toDegrees(Math.acos(cosine));
        double penetration=ammo.penetrationAt(distance);
        if(thickness<=0)return new Result(Outcome.PENETRATED,penetration,0,angle);
        double effective=thickness/Math.max(.01,cosine);
        Outcome outcome=angle>=ammo.ricochetDegrees()?Outcome.RICOCHET:
                penetration>=effective?Outcome.PENETRATED:Outcome.STOPPED;
        return new Result(outcome,penetration,effective,angle);
    }
    public static double remainingArmor(M4ShermanEntity tank,M4ShermanEntity.HitboxPart part,double thickness){
        if(part==M4ShermanEntity.HitboxPart.HULL || part==M4ShermanEntity.HitboxPart.FRONT_ARMOR)
            return tank.hullBreached()?0:thickness;
        return tank.isComponentDestroyed(part)?0:thickness;
    }

    // Use damage after range falloff. Larger shells with surplus penetration inflict
    // more structural damage; glancing penetrations and small arms do less.
    public static float componentDamage(float damage,int caliber,Result impact){
        if(impact.outcome()!=Outcome.PENETRATED)return 0;
        if(caliber<=0)return damage;
        double reserve=Math.max(0,Math.min(1,1-impact.effectiveArmor()/Math.max(1,impact.penetration())));
        return (float)(damage*(.85+reserve*Math.min(1.5,caliber/70.0)));
    }

    public static boolean impact(LibraryProjectileEntity shell,EntityHitResult hit) {
        Entity target=hit.getEntity();ArmorProfile p=profile(target);if(p==null)return false;
        Vec3 direction=shell.getDeltaMovement().normalize();
        Contact c=firstContact(target,hit.getLocation().subtract(direction.scale(.05)),hit.getLocation().add(direction.scale(.05)));
        if(c==null)c=firstContact(target,hit.getLocation().subtract(direction.scale(16)),hit.getLocation().add(direction.scale(.1)));
        if(c==null) {
            VehicleHitSounds.play(target,hit.getLocation(),shell,shell.getDefinition().damage()>=12,false,
                    ProjectileLibrary.isPellet(shell.getDefinition()));
            return true;
        }
        double thickness=c.thickness()>=0?c.thickness():switch(c.face()) {
            case 0 -> c.turret()?p.turretFront():p.front();
            case 1 -> c.turret()?p.turretRear():p.rear();
            case 2,3 -> c.turret()?p.turretSide():p.side();
            case 4 -> p.roof(); default -> p.belly();
        };
        var part=c.part()!=null?c.part():c.turret()?M4ShermanEntity.HitboxPart.TURRET:
                    c.face()==0?M4ShermanEntity.HitboxPart.FRONT_ARMOR:M4ShermanEntity.HitboxPart.HULL;
        if(target instanceof M4ShermanEntity tank)thickness=remainingArmor(tank,part,thickness);
        // A direct HE impact stresses the struck assembly. Splash is handled once
        // by the ordinary explosion and cannot trigger a penetrating rack hit.
        if(target instanceof M4ShermanEntity tank && ProjectileLibrary.isHighExplosive(shell.getDefinition())){
            float power=ProjectileLibrary.blastPower(shell.getDefinition());
            tank.damageComponent(part,(float)(power*power*8.5/(1+thickness/45.0)));
            return true;
        }
        Result result=resolve(shell.getDefinition().ballistics(),thickness,direction,c.normal(),shell.getTravelDistance());
        if(target.level() instanceof ServerLevel server) {
            server.sendParticles(result.outcome()==Outcome.PENETRATED?ParticleTypes.CRIT:net.satinmeat750112.armsandarmistice.particle.ModParticles.SMOKE.get(),
                    hit.getLocation().x,hit.getLocation().y,hit.getLocation().z,6,.08,.08,.08,.025);
            VehicleHitSounds.play(target,hit.getLocation(),shell,shell.getDefinition().damage()>=12,
                    result.outcome()==Outcome.RICOCHET,ProjectileLibrary.isPellet(shell.getDefinition()));
        }
        if(result.outcome()!=Outcome.PENETRATED)return true;
        float damage=shell.getDefinition().damageAt(shell.getTravelDistance());
        if(ProjectileLibrary.isPellet(shell.getDefinition()))damage*=Math.max(.25F,1F-(float)Math.max(0,shell.getTravelDistance()-15)*.015F);
        if(target instanceof M4ShermanEntity tank) {
            if (!tank.getPassengers().isEmpty())
                net.satinmeat750112.armsandarmistice.event.TankGunnerEvents.afterPenetration(
                        tank, c.point(), direction, damage, tank.damageSources().thrown(shell, shell.getOwner()));
            damage=componentDamage(damage,shell.getDefinition().caliberMm(),result);
            tank.damageInternals(c.point(),direction,damage);
            if(!tank.isAlive())return true;
            tank.damageComponent(part,damage);
            if(!(tank instanceof net.satinmeat750112.armsandarmistice.entity.custom.MarkVEntity)
                    && !c.turret() && c.face()==1 && tank.isAlive())
                tank.damageComponent(M4ShermanEntity.HitboxPart.ENGINE,damage*.5F);
        } else target.hurt(target.damageSources().thrown(shell,shell.getOwner()),damage);
        return true;
    }
}
