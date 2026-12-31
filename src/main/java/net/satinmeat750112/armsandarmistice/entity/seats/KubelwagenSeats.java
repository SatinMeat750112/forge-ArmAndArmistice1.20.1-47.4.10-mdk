package net.satinmeat750112.armsandarmistice.entity.seats;

import net.minecraft.world.phys.Vec3;

// Model pixels from the vehicle origin (X, up, forward). 16 pixels = 1 block.
// Neutral pose before rider height and offsets. Edit only the Vec3 adjustments below.
// Live coordinates: evaluate VehicleSeats.currentPixels(vehicle, x, y, z) in VehicleSeats.place.
final class KubelwagenSeats {
    static final Vec3[] OFFSETS = {
        // Base (7.525, 9.975, 4.4)
        new Vec3(0, 0, 0), // Seat 0 - Driver
        // Base (-6.225, 9.975, 4.4)
        new Vec3(0, 0, 0), // Seat 1 - Passenger 1
        // Base (7.525, 9.975, -13.35)
        new Vec3(0, 0, 0), // Seat 2 - Passenger 2
        // Base (-6.225, 9.975, -13.35)
        new Vec3(0, 0, 0), // Seat 3 - Passenger 3
    };
}
