package net.satinmeat750112.armsandarmistice.entity.seats;

import net.minecraft.world.phys.Vec3;

// Model pixels from the vehicle origin (X, up, forward). 16 pixels = 1 block.
// Neutral pose before rider height and offsets. Edit only the Vec3 adjustments below.
// Live coordinates: evaluate VehicleSeats.currentPixels(vehicle, x, y, z) in VehicleSeats.place.
final class MarkVSeats {
    static final Vec3[] OFFSETS = {
        // Base (0, 16.8, 58.4)
        new Vec3(0, 0, 0), // Seat 0 - Driver / commander / main gunner
        // Base (0, 12.8, -44.0)
        new Vec3(0, 0, 0), // Seat 1 - Rear gunner
    };
}
