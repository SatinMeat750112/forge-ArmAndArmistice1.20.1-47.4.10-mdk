package net.satinmeat750112.armsandarmistice.projectile;

/** Gameplay RHA-equivalent millimetres at normal incidence; ranges are blocks. */
public record BallisticProfile(double penetrationNear, double penetrationFar,
                               double farRange, double ricochetDegrees) {
    public static final BallisticProfile NONE = new BallisticProfile(0, 0, 1, 90);
    public BallisticProfile {
        if (!Double.isFinite(penetrationNear) || !Double.isFinite(penetrationFar)
                || !Double.isFinite(farRange) || !Double.isFinite(ricochetDegrees)
                || penetrationNear < 0 || penetrationFar < 0 || penetrationFar > penetrationNear
                || farRange <= 0 || ricochetDegrees <= 0 || ricochetDegrees > 90)
            throw new IllegalArgumentException("Invalid ballistic profile");
    }
    public double penetrationAt(double distance) {
        double t = Math.max(0, Math.min(1, distance / farRange));
        return penetrationNear + (penetrationFar - penetrationNear) * t;
    }
}
