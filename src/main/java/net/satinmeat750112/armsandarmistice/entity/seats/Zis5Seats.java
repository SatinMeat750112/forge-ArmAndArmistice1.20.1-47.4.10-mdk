package net.satinmeat750112.armsandarmistice.entity.seats;

import net.minecraft.world.phys.Vec3;

// Model pixels from the vehicle origin (X, up, forward). 16 pixels = 1 block.
// Neutral pose before rider height and offsets. Edit only the Vec3 adjustments below.
// Live coordinates: evaluate VehicleSeats.currentPixels(vehicle, x, y, z) in VehicleSeats.place.
final class Zis5Seats {
    static final Vec3[] OFFSETS = {
        // Base (9.75, 14.20572, 14.275)
        new Vec3(0, 0, 0), // Seat 0 - Driver
        // Base (-8.75, 14.20572, 14.275)
        new Vec3(0, 0, 0), // Seat 1 - Passenger 1
        // Base (-22.0, 22.95572, -6.725)
        new Vec3(0, 0, 0), // Seat 2 - Passenger 2
        // Base (-22.0, 22.95572, -20.475)
        new Vec3(0, 0, 0), // Seat 3 - Passenger 3
        // Base (-22.0, 22.95572, -41.475)
        new Vec3(0, 0, 0), // Seat 4 - Passenger 4
        // Base (-22.0, 22.95572, -57.975)
        new Vec3(0, 0, 0), // Seat 5 - Passenger 5
        // Base (20.0, 22.95572, -57.975)
        new Vec3(0, 0, 0), // Seat 6 - Passenger 6
        // Base (20.0, 22.95572, -41.475)
        new Vec3(0, 0, 0), // Seat 7 - Passenger 7
        // Base (20.0, 22.95572, -20.475)
        new Vec3(0, 0, 0), // Seat 8 - Passenger 8
        // Base (20.0, 22.95572, -6.725)
        new Vec3(0, 0, 0), // Seat 9 - Passenger 9
    };
}
