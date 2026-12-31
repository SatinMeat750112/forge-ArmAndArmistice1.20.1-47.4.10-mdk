package net.satinmeat750112.armsandarmistice.entity.seats;

import net.minecraft.world.phys.Vec3;

// Model pixels from the vehicle origin (X, up, forward). 16 pixels = 1 block.
// Neutral pose before rider height and offsets. Edit only the Vec3 adjustments below.
// Live coordinates: evaluate VehicleSeats.currentPixels(vehicle, x, y, z) in VehicleSeats.place.
final class PantherGSeats {
    static final Vec3[] OFFSETS = {
        // Commander / driver (5.06477, 34.57276, -10.87267) (inside: Y - 21.6). Gunner (-6.4, 28.8, 1.6).
        new Vec3(0, 0, 0), // Seat 0 - Commander / driver and gunner modes (same rider)
        new Vec3(0, 0, 0), // Seat 1 - Unused (single rider)
    };
}
