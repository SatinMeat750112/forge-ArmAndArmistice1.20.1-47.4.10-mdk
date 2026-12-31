package net.satinmeat750112.armsandarmistice.entity.seats;

import net.minecraft.world.phys.Vec3;

// Model pixels from the vehicle origin (X, up, forward). 16 pixels = 1 block.
// Neutral pose before rider height and offsets. Edit only the Vec3 adjustments below.
// Live coordinates: evaluate VehicleSeats.currentPixels(vehicle, x, y, z) in VehicleSeats.place.
final class ChevyG506Seats {
    static final Vec3[] OFFSETS = {
        // Base (-6.3, 21.0, 9.0)
        new Vec3(0, 0, 0), // Seat 0 - Driver
        // Base (7.0, 21.0, 9.0)
        new Vec3(0, 0, 0), // Seat 1 - Passenger 1
        // Base (-10.0, 22.0, -14.0)
        new Vec3(0, 0, 0), // Seat 2 - Passenger 2
        // Base (10.0, 22.0, -14.0)
        new Vec3(0, 0, 0), // Seat 3 - Passenger 3
        // Base (-10.0, 22.0, -31.0)
        new Vec3(0, 0, 0), // Seat 4 - Passenger 4
        // Base (10.0, 22.0, -31.0)
        new Vec3(0, 0, 0), // Seat 5 - Passenger 5
        // Base (-10.0, 22.0, -48.0)
        new Vec3(0, 0, 0), // Seat 6 - Passenger 6
        // Base (10.0, 22.0, -48.0)
        new Vec3(0, 0, 0), // Seat 7 - Passenger 7
    };
}
