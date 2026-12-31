package net.satinmeat750112.armsandarmistice.entity.seats;

import net.minecraft.world.phys.Vec3;

// Model pixels from the vehicle origin (X, up, forward). 16 pixels = 1 block.
// Neutral pose before rider height and offsets. Edit only the Vec3 adjustments below.
// Live coordinates: evaluate VehicleSeats.currentPixels(vehicle, x, y, z) in VehicleSeats.place.
final class KatyushaSeats {
    static final Vec3[] OFFSETS = {
        // Base (-6.25, 15.747, 8.398)
        new Vec3(0, 0, 0), // Seat 0 - Driver / launcher operator
        // Base (7.75, 15.747, 8.398)
        new Vec3(0, 0, 0), // Seat 1 - Passenger 1
    };
}
