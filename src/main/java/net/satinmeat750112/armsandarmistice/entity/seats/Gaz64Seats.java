package net.satinmeat750112.armsandarmistice.entity.seats;

import net.minecraft.world.phys.Vec3;

// Model pixels from the vehicle origin (X, up, forward). 16 pixels = 1 block.
// Neutral pose before rider height and offsets. Edit only the Vec3 adjustments below.
// Live coordinates: evaluate VehicleSeats.currentPixels(vehicle, x, y, z) in VehicleSeats.place.
final class Gaz64Seats {
    static final Vec3[] OFFSETS = {
        // Base (-8.79, 11.67008, -3.98337)
        new Vec3(17, -3, 0), // Seat 0 - Driver
        // Base (9.21, 11.67008, -3.98337)
        new Vec3(-17, -3, 0), // Seat 1 - Passenger 1
        // Base (-5.29, 11.67008, -18.73337)
        new Vec3(-3, -3, -2), // Seat 2 - Passenger 2
        // Base (5.21, 11.67008, -18.73337)
        new Vec3(3, -3, -2), // Seat 3 - Passenger 3
    };
}
