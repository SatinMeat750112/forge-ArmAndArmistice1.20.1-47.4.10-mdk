package net.satinmeat750112.armsandarmistice.armor;

import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/** Representative armor zones, not a mesh-level reconstruction. Thickness is millimetres. */
public record ArmorProfile(double front, double side, double rear, double roof,
        double belly, double frontSlope, double turretFront, double turretSide,
        double turretRear, AABB hull, AABB turret, Vec3 hullPivot, Vec3 turretPivot) {
    public ArmorProfile(double front,double side,double rear,double roof,double belly,double frontSlope,
            double turretFront,double turretSide,double turretRear,AABB hull,AABB turret) {
        this(front,side,rear,roof,belly,frontSlope,turretFront,turretSide,turretRear,hull,turret,Vec3.ZERO,Vec3.ZERO);
    }
    public ArmorProfile withGeometry(AABB hull,AABB turret,Vec3 hullPivot,Vec3 turretPivot) {
        return new ArmorProfile(front,side,rear,roof,belly,frontSlope,turretFront,turretSide,turretRear,
                hull,turret,hullPivot,turretPivot);
    }
    public ArmorProfile {
        for (double value : new double[]{front, side, rear, roof, belly, turretFront, turretSide, turretRear})
            if (!Double.isFinite(value) || value < 0) throw new IllegalArgumentException("Invalid armor thickness");
        if (hull == null || !Double.isFinite(frontSlope) || Math.abs(frontSlope) >= 90)
            throw new IllegalArgumentException("Invalid armor geometry");
        java.util.Objects.requireNonNull(hullPivot);
        java.util.Objects.requireNonNull(turretPivot);
    }
}
