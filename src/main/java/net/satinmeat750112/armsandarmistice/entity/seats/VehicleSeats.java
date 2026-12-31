package net.satinmeat750112.armsandarmistice.entity.seats;

import java.util.Map;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.registries.ForgeRegistries;

public final class VehicleSeats {
    private VehicleSeats() {}
    private static final Map<String, Vec3[]> SEATS = Map.ofEntries(
        Map.entry("built_ship", BuiltShipSeats.OFFSETS),
        Map.entry("sdkfz_751", Sdkfz751Seats.OFFSETS),
        Map.entry("m4_sherman", M4ShermanSeats.OFFSETS),
        Map.entry("tiger_h1_var2", TigerH1Var2Seats.OFFSETS),
        Map.entry("tiger_ii", TigerIISeats.OFFSETS),
        Map.entry("t34_85", T3485Seats.OFFSETS),
        Map.entry("a7v", A7vSeats.OFFSETS),
        Map.entry("mark_v", MarkVSeats.OFFSETS),
        Map.entry("t34_57", T3457Seats.OFFSETS),
        Map.entry("panzer_iv_f2", PanzerIvF2Seats.OFFSETS),
        Map.entry("stug_iii_g", StugIiiGSeats.OFFSETS),
        Map.entry("l3_33", L333Seats.OFFSETS),
        Map.entry("l3_33_flamethrower", L333FlamethrowerSeats.OFFSETS),
        Map.entry("l3_35", L335Seats.OFFSETS),
        Map.entry("matilda_ii", MatildaIiSeats.OFFSETS),
        Map.entry("churchill_iii", ChurchillIiiSeats.OFFSETS),
        Map.entry("panther_g", PantherGSeats.OFFSETS),
        Map.entry("flak_88", Flak88Seats.OFFSETS),
        Map.entry("char_b1", CharB1Seats.OFFSETS),
        Map.entry("kv2", Kv2Seats.OFFSETS),
        Map.entry("m3_stuart", M3StuartSeats.OFFSETS),
        Map.entry("t26", T26Seats.OFFSETS),
        Map.entry("panzer_2c", Panzer2cSeats.OFFSETS),
        Map.entry("polish_wz_37", PolishWz37Seats.OFFSETS),
        Map.entry("kubelwagen", KubelwagenSeats.OFFSETS),
        Map.entry("katyusha", KatyushaSeats.OFFSETS),
        Map.entry("gaz64", Gaz64Seats.OFFSETS),
        Map.entry("chevy_g506", ChevyG506Seats.OFFSETS),
        Map.entry("zis5", Zis5Seats.OFFSETS)
    );

    /**
     * IntelliJ: break at move.accept below and evaluate currentPixels(vehicle, x, y, z).
     * Returns final rider coordinates relative to the vehicle origin in the same yaw
     * frame as OFFSETS. Includes chassis tilt, rider height and active pose changes.
     * Called only by the debugger, with no extra work on normal riding ticks.
     */
    public static Vec3 currentPixels(Entity vehicle, double x, double y, double z) {
        return new Vec3(x, y, z).subtract(vehicle.position())
                .yRot((float)Math.toRadians(vehicle.getYRot())).scale(16.0);
    }

    public static void place(Entity vehicle, int index, Entity.MoveFunction move, Entity rider,
                             double x, double y, double z) {
        var key = ForgeRegistries.ENTITY_TYPES.getKey(vehicle.getType());
        Vec3[] seats = key == null ? null : SEATS.get(key.getPath());
        if (seats != null && index >= 0 && index < seats.length) {
            Vec3 adjustment = seats[index];
            if (adjustment.lengthSqr() != 0) {
                Vec3 delta = adjustment.scale(1.0 / 16).yRot((float)-Math.toRadians(vehicle.getYRot()));
                x += delta.x;
                y += delta.y;
                z += delta.z;
            }
        }
        move.accept(rider, x, y, z);
    }
}
