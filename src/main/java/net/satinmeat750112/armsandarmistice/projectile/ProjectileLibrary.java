package net.satinmeat750112.armsandarmistice.projectile;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Collection;
import java.util.List;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.satinmeat750112.armsandarmistice.entity.ModEntities;
import net.satinmeat750112.armsandarmistice.item.Moditems;

/** Reusable catalog and server-side launcher for future weapons and ammunition. */
public final class ProjectileLibrary {
    private static final Map<ResourceLocation, ProjectileDefinition> DEFINITIONS = new LinkedHashMap<>();
    public static final ProjectileDefinition M13_ROCKET = register(new ProjectileDefinition(id("m13_rocket"), () -> Moditems.M13_ROCKET.get(), 0, 6F, 500, id("geo/m13_rocket.geo.json"),id("textures/entity/m13_rocket.png"),id("animations/shell_projectile.animation.json"),BallisticProfile.NONE,.08,130));
    public static final ProjectileDefinition SHELL_75MM = register(new ProjectileDefinition(
            id("shell_75mm"), () -> Moditems.SHELL_75MM.get(), cannonDamage(75), 6.0F, 400,
            id("geo/shell_75mm.geo.json"), id("textures/entity/shell_75mm.png"),
            id("animations/shell_projectile.animation.json"), new BallisticProfile(92, 60, 1000, 75), .04D, 75));

    public static final ProjectileDefinition ROUND_556 = register(new ProjectileDefinition(
            id("round_556"), () -> Moditems.ROUND_556.get(), 12F, 9F, 80,
            id("geo/round_556.geo.json"), id("textures/entity/m16.png"),
            id("animations/shell_projectile.animation.json"), new BallisticProfile(6, 1, 450, 70), .010D));
    public static final ProjectileDefinition ROUND_792_MAUSER = register(new ProjectileDefinition(
            id("round_792_mauser"), () -> Moditems.ROUND_792_MAUSER.get(), 14F, 8F, 80,
            id("geo/round_792_mauser.geo.json"), id("textures/entity/kar98k_scoped.png"),
            id("animations/shell_projectile.animation.json"), new BallisticProfile(8, 2, 500, 70), .012D));
    public static final ProjectileDefinition ROUND_303 = register(new ProjectileDefinition(
            id("round_303"), () -> Moditems.ROUND_303.get(), 14F, 8F, 80,
            id("geo/round_792_mauser.geo.json"), id("textures/entity/kar98k_scoped.png"),
            id("animations/shell_projectile.animation.json"), new BallisticProfile(8, 2, 500, 70), .012D));
    public static final ProjectileDefinition ROUND_792_MG = register(new ProjectileDefinition(
            id("round_792_mg"), () -> Moditems.ROUND_792_MG.get(), 14F, 8F, 80,
            id("geo/round_792_mauser.geo.json"), id("textures/entity/kar98k_scoped.png"),
            id("animations/shell_projectile.animation.json"), new BallisticProfile(8, 2, 500, 70), .012D));
    public static final ProjectileDefinition ROUND_45_ACP = register(new ProjectileDefinition(
            id("round_45_acp"), () -> Moditems.ROUND_45_ACP.get(), 12.0F, 6.0F, 40,
            id("geo/bullet_45_acp.geo.json"), id("textures/entity/colt_1911.png"),
            id("animations/shell_projectile.animation.json"), new BallisticProfile(2, .5, 100, 65)));

    public static final ProjectileDefinition PELLET_12G_1 = register(new ProjectileDefinition(
            id("pellet_12g_1"), () -> Moditems.SHELL_12_GAUGE.get(), 3.0F, 5.0F, 13,
            id("geo/pellet_12g_1.geo.json"), id("textures/entity/model10.png"),
            id("animations/shell_projectile.animation.json"), new BallisticProfile(.8, .1, 60, 60)));
    public static final ProjectileDefinition PELLET_12G_2 = register(new ProjectileDefinition(
            id("pellet_12g_2"), () -> Moditems.SHELL_12_GAUGE.get(), 3.0F, 5.0F, 13,
            id("geo/pellet_12g_2.geo.json"), id("textures/entity/model10.png"),
            id("animations/shell_projectile.animation.json"), new BallisticProfile(.8, .1, 60, 60)));

    // Per-gun AP profiles reuse the existing shell visual until dedicated meshes are supplied.
    public static final ProjectileDefinition PANZER_IV_AP = shell("panzer_iv_ap", 75, 116, 82);
    public static final ProjectileDefinition TIGER_AP = shell("tiger_88_ap", 88, 140, 112);
    public static final ProjectileDefinition T34_85_AP = shell("t34_85_ap", 85, 130, 95);
    public static final ProjectileDefinition T34_57_AP = shell("t34_57_ap", 57, 110, 75);
    public static final ProjectileDefinition SDKFZ_50_AP = shell("sdkfz_50_ap", 50, 90, 60);
    public static final ProjectileDefinition PANZER_20_AP = register(new ProjectileDefinition(
            id("panzer_20_ap"), () -> Moditems.ROUND_20X138MMB.get(), cannonDamage(20), 8.0F, 500,
            id("geo/round_20x138mmb.geo.json"), id("textures/entity/round_20x138mmb.png"),
            id("animations/shell_projectile.animation.json"), new BallisticProfile(35, 10, 1000, 75), .04D, 20));
    public static final ProjectileDefinition A7V_57MM = register(new ProjectileDefinition(
            id("a7v_57mm"), () -> Moditems.SHELL_6_POUNDER.get(), cannonDamage(57), 5F, 300,
            id("geo/shell_6_pounder.geo.json"), id("textures/entity/shell_75mm.png"),
            id("animations/shell_projectile.animation.json"), new BallisticProfile(30,12,600,75), .04D,57));
    public static final ProjectileDefinition MARK_V_6_POUNDER = register(new ProjectileDefinition(
            id("mark_v_6_pounder"), () -> Moditems.SHELL_6_POUNDER.get(), cannonDamage(57), 5F, 300,
            id("geo/shell_6_pounder.geo.json"), id("textures/entity/shell_75mm.png"),
            id("animations/shell_projectile.animation.json"), new BallisticProfile(30,12,600,75), .04D,57));
    public static final ProjectileDefinition CHURCHILL_6_POUNDER = register(new ProjectileDefinition(
            id("churchill_6_pounder"), () -> Moditems.SHELL_6_POUNDER.get(), cannonDamage(57), 8F, 500,
            id("geo/shell_6_pounder.geo.json"), id("textures/entity/shell_75mm.png"),
            id("animations/shell_projectile.animation.json"), new BallisticProfile(110,75,1000,75), .04D,57));
    public static final ProjectileDefinition MATILDA_2_POUNDER = register(new ProjectileDefinition(
            id("matilda_2_pounder"), () -> Moditems.SHELL_2_POUNDER.get(), cannonDamage(40), 8F, 500,
            id("geo/shell_2_pounder.geo.json"), id("textures/entity/shell_75mm.png"),
            id("animations/shell_projectile.animation.json"), new BallisticProfile(75,40,1000,75), .04D,40));
    public static final ProjectileDefinition L3_8MM = register(new ProjectileDefinition(
            id("l3_8mm"), () -> Moditems.ROUND_8MM_L3.get(),12F,8F,100,
            id("geo/round_792_mauser.geo.json"),id("textures/entity/kar98k_scoped.png"),
            id("animations/shell_projectile.animation.json"),new BallisticProfile(8,2,500,70),.012D));
    public static final ProjectileDefinition T26_45MM = register(new ProjectileDefinition(
            id("t26_45mm"), () -> Moditems.SHELL_45MM.get(), cannonDamage(45), 8F,500,
            id("geo/shell_45mm.geo.json"),id("textures/entity/shell_75mm.png"),
            id("animations/shell_projectile.animation.json"),new BallisticProfile(70,40,1000,75),.04D,45));
    public static final ProjectileDefinition M3_37MM = register(new ProjectileDefinition(
            id("m3_stuart_45mm"), () -> Moditems.SHELL_37MM.get(), cannonDamage(37), 8F,500,
            id("geo/shell_37mm.geo.json"),id("textures/entity/shell_75mm.png"),
            id("animations/shell_projectile.animation.json"),new BallisticProfile(65,35,1000,75),.04D,37));
    public static final ProjectileDefinition KV2_152MM = register(new ProjectileDefinition(
            id("kv2_45mm"), () -> Moditems.SHELL_152MM.get(), cannonDamage(152), 8F,500,
            id("geo/shell_152mm.geo.json"),id("textures/entity/shell_75mm.png"),
            id("animations/shell_projectile.animation.json"),new BallisticProfile(110,85,1000,75),.04D,152));
    public static final ProjectileDefinition CHAR_B1_75MM = shell("char_b1_75mm",75,65,40);
    public static final ProjectileDefinition CHAR_B1_47MM = register(new ProjectileDefinition(
            id("char_b1_45mm"), () -> Moditems.SHELL_47MM.get(), cannonDamage(47), 8F,500,
            id("geo/shell_47mm.geo.json"),id("textures/entity/shell_75mm.png"),
            id("animations/shell_projectile.animation.json"),new BallisticProfile(70,40,1000,75),.04D,47));
    public static final ProjectileDefinition WZ37_AP = shell("wz37_ap", 37, 55, 30);
    public static final ProjectileDefinition MG_792 = register(new ProjectileDefinition(
            id("mg_792"), () -> net.minecraft.world.item.Items.FIRE_CHARGE, 12F, 6F, 60,
            id("geo/bullet_45_acp.geo.json"), id("textures/entity/colt_1911.png"),
            id("animations/shell_projectile.animation.json"),new BallisticProfile(8,2,250,70)));
    public static final ProjectileDefinition PANTHER_75MM = shell("panther_75mm_ap",75,160,120);
    private static final Map<Integer, ProjectileDefinition> HE_DEFINITIONS = new LinkedHashMap<>();
    static {
        registerHE(20, () -> Moditems.HE_20MM.get());
        registerHE(37, () -> Moditems.HE_37MM.get());
        registerHE(40, () -> Moditems.HE_40MM.get());
        registerHE(45, () -> Moditems.HE_45MM.get());
        registerHE(47, () -> Moditems.HE_47MM.get());
        registerHE(50, () -> Moditems.HE_50MM.get());
        registerHE(57, () -> Moditems.HE_57MM.get());
        registerHE(75, () -> Moditems.HE_75MM.get());
        registerHE(85, () -> Moditems.HE_85MM.get());
        registerHE(88, () -> Moditems.HE_88MM.get());
        registerHE(152, () -> Moditems.HE_152MM.get());
        registerHE(356, () -> net.satinmeat750112.armsandarmistice.naval.NavalContent.SHELL.get());
        registerHE(155, () -> net.satinmeat750112.armsandarmistice.naval.NavalContent.SHELL_155.get());
        registerHE(380, () -> net.satinmeat750112.armsandarmistice.naval.NavalContent.SHELL_380.get());
        registerHE(460, () -> net.satinmeat750112.armsandarmistice.naval.NavalContent.SHELL_460.get());
    }
    private static void registerHE(int caliber, java.util.function.Supplier<net.minecraft.world.item.Item> ammo) {
        HE_DEFINITIONS.put(caliber,register(new ProjectileDefinition(id("he_"+caliber+"mm"),ammo,0,caliber==155?46F:caliber==380?41F:caliber==460?39F:caliber==356?(float)net.satinmeat750112.armsandarmistice.naval.NavalBallistics.SPEED:8F,500,
                id("geo/he_"+caliber+"mm.geo.json"),id("textures/entity/shell_75mm.png"),
                id("animations/shell_projectile.animation.json"),new BallisticProfile(0,0,1000,75),(caliber>=356||caliber==155)?net.satinmeat750112.armsandarmistice.naval.NavalBallistics.GRAVITY:.04D,caliber)));
    }
    public static ProjectileDefinition highExplosiveFor(ProjectileDefinition standard) {return HE_DEFINITIONS.get(standard.caliberMm());}
    public static boolean isHighExplosive(ProjectileDefinition definition) {return HE_DEFINITIONS.containsValue(definition);}
    public static float blastPower(ProjectileDefinition definition) {
        return isHighExplosive(definition)?Math.min(4.5F,.65F+definition.caliberMm()/40F):0F;
    }
    /** Gameplay scaling by bore area; penetration remains specific to each gun. */
    private static float cannonDamage(int caliberMm) { return Math.round(12F + .005F * caliberMm * caliberMm); }
    private static ProjectileDefinition shell(String name,int caliberMm,double near,double far) {
        return register(new ProjectileDefinition(id(name), () -> name.equals("wz37_ap")
                ? Moditems.WZ37_AP_ROUND.get() : name.equals("tiger_88_ap") ? Moditems.SHELL_88MM.get() : Moditems.SHELL_75MM.get(),cannonDamage(caliberMm),8.0F,500,
                id(name.equals("tiger_88_ap") ? "geo/shell_88mm.geo.json" : "geo/shell_75mm.geo.json"),
                id(name.equals("tiger_88_ap") ? "textures/entity/shell_88mm.png" : "textures/entity/shell_75mm.png"),
                id("animations/shell_projectile.animation.json"),new BallisticProfile(near,far,1000,75), .04D, caliberMm));
    }
    public static ProjectileDefinition mainGun(Entity vehicle) {
        String name = net.minecraftforge.registries.ForgeRegistries.ENTITY_TYPES.getKey(vehicle.getType()).getPath();
        return switch(name) {
            case "l3_35", "l3_33", "l3_33_flamethrower" -> L3_8MM;
            case "t26" -> T26_45MM;
            case "m3_stuart" -> M3_37MM;
            case "kv2" -> KV2_152MM;
            case "char_b1" -> CHAR_B1_47MM;
            case "flak_88" -> TIGER_AP;
            case "panther_g" -> PANTHER_75MM;
            case "a7v" -> A7V_57MM;
            case "mark_v" -> MARK_V_6_POUNDER;
            case "churchill_iii" -> CHURCHILL_6_POUNDER;
            case "matilda_ii" -> MATILDA_2_POUNDER;
            case "stug_iii_g", "panzer_iv_f2" -> PANZER_IV_AP; case "tiger_ii", "tiger_h1_var2" -> TIGER_AP;
            case "t34_85" -> T34_85_AP; case "t34_57" -> T34_57_AP;
            case "sdkfz_234" -> SDKFZ_50_AP; case "panzer_2c" -> PANZER_20_AP;
            default -> SHELL_75MM;
        };
    }

    public static boolean isSmallArms(ProjectileDefinition definition) {
        return definition == ROUND_303 || definition == L3_8MM || definition == ROUND_556 || definition == ROUND_792_MAUSER || definition == ROUND_792_MG || definition == ROUND_45_ACP || definition == MG_792 || isPellet(definition);
    }
    public static boolean isPellet(ProjectileDefinition definition) {
        return definition == PELLET_12G_1 || definition == PELLET_12G_2;
    }
    public static void launchBuckshot(Level level, Entity owner, Vec3 muzzle, Vec3 direction) {
        launchSpread(level, owner, List.of(PELLET_12G_1, PELLET_12G_2), muzzle, direction, 9, 3.5);
    }
    /** Reusable, server-generated cone; alternate author meshes without changing pellet damage. */
    public static void launchSpread(Level level, Entity owner, List<ProjectileDefinition> variants,
                                    Vec3 muzzle, Vec3 direction, int count, double halfAngleDegrees) {
        if (level.isClientSide || variants.isEmpty() || count < 1 || count > 32
                || !Double.isFinite(halfAngleDegrees) || halfAngleDegrees < 0 || halfAngleDegrees > 45
                || !Double.isFinite(direction.lengthSqr()) || direction.lengthSqr() < 1.0E-8)
            throw new IllegalArgumentException("Invalid server pellet volley");
        Vec3 forward = direction.normalize();
        Vec3 reference = Math.abs(forward.y) > .99 ? new Vec3(1, 0, 0) : new Vec3(0, 1, 0);
        Vec3 right = forward.cross(reference).normalize();
        Vec3 up = right.cross(forward).normalize();
        double phase = level.random.nextDouble() * Math.PI * 2;
        double cone = Math.tan(Math.toRadians(halfAngleDegrees));
        for (int i = 0; i < count; i++) {
            // One center pellet and a rotated, evenly distributed disk around the sight ray.
            double radius = cone * Math.sqrt((double)i / Math.max(1, count - 1));
            double angle = phase + i * 2.399963229728653;
            Vec3 shot = forward.add(right.scale(radius * Math.cos(angle)))
                    .add(up.scale(radius * Math.sin(angle))).normalize();
            launch(level, owner, variants.get(i % variants.size()), muzzle, shot);
        }
    }

    @FunctionalInterface
    public interface ImpactHandler {
        /** Return true when target damage was handled; the projectile still despawns. */
        boolean handle(LibraryProjectileEntity shell, net.minecraft.world.phys.EntityHitResult hit);
    }
    private static final java.util.List<ImpactHandler> IMPACT_HANDLERS = new java.util.ArrayList<>();
    public static void registerImpactHandler(ImpactHandler handler) {
        IMPACT_HANDLERS.add(java.util.Objects.requireNonNull(handler));
    }
    static boolean handleImpact(LibraryProjectileEntity shell, net.minecraft.world.phys.EntityHitResult hit) {
        for (ImpactHandler handler : IMPACT_HANDLERS) if (handler.handle(shell, hit)) return true;
        return false;
    }

    private ProjectileLibrary() {}
    private static ResourceLocation id(String path) { return new ResourceLocation("arms_and_armistice", path); }

    /** Register the same definitions on both sides during mod setup. */
    public static ProjectileDefinition register(ProjectileDefinition definition) {
        if (DEFINITIONS.putIfAbsent(definition.id(), definition) != null)
            throw new IllegalArgumentException("Duplicate projectile: " + definition.id());
        return definition;
    }

    public static Collection<ProjectileDefinition> definitions() { return List.copyOf(DEFINITIONS.values()); }
    public static ProjectileDefinition get(ResourceLocation id) {
        return DEFINITIONS.getOrDefault(id, SHELL_75MM);
    }

    public static LibraryProjectileEntity launch(Level level, Entity owner, ProjectileDefinition definition,
                                                  Vec3 muzzle, Vec3 direction) {
        if (level.isClientSide) throw new IllegalStateException("Launch projectiles on the server");
        if (!DEFINITIONS.containsKey(definition.id()) || direction.lengthSqr() < 1.0E-8D)
            throw new IllegalArgumentException("Unregistered projectile or empty direction");
        LibraryProjectileEntity shell = new LibraryProjectileEntity(ModEntities.LIBRARY_PROJECTILE.get(), level);
        shell.setDefinition(definition);
        shell.setOwner(owner);
        // Keep the actual firer even if they dismount or change crew roles before impact.
        Entity firer = owner;
        if (owner instanceof net.satinmeat750112.armsandarmistice.entity.custom.M4ShermanEntity tank) {
            firer = tank.getPassengers().stream().filter(tank::isGunner).findFirst().orElse(null);
        }
        if (firer instanceof net.minecraft.server.level.ServerPlayer player)
            shell.getPersistentData().putUUID("AA_Firer", player.getUUID());
        shell.setPos(muzzle.x, muzzle.y, muzzle.z);
        shell.shoot(direction.x, direction.y, direction.z, definition.speed(), 0.0F);
        if (ProjectileDebug.enabled(level)) shell.freezeForDebug(muzzle, direction);
        shell.synchronizeMotion();
        level.addFreshEntity(shell);
        return shell;
    }
}
