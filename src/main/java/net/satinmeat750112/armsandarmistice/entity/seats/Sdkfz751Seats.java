package net.satinmeat750112.armsandarmistice.entity.seats;

import net.minecraft.world.phys.Vec3;

// Model pixels from the vehicle origin (X, up, forward). 16 pixels = 1 block.
// Neutral pose before rider height and offsets. Edit only the Vec3 adjustments below.
// Live coordinates: evaluate VehicleSeats.currentPixels(vehicle, x, y, z) in VehicleSeats.place.
final class Sdkfz751Seats {
    static final Vec3[] OFFSETS = {
        // Base (-7.75, 20.0424, -3.95)
        new Vec3(15, -3, 0), // Seat 0 - Driver
        // Base (7.75, 20.0424, -3.95)
        new Vec3(-15, -3, 0), // Seat 1 - Passenger 1
        // Base (-7.75, 20.0424, -22.7)
        new Vec3(0, -3, 0), // Seat 2 - Passenger 2
        // Base (7.75, 20.0424, -22.7)
        new Vec3(0, -3, 0), // Seat 3 - Passenger 3
        // Base (-7.75, 20.0424, -41.45)
        new Vec3(0, -3, 0), // Seat 4 - Passenger 4
        // Base (7.75, 20.0424, -41.45)
        new Vec3(0, -3, 0), // Seat 5 - Passenger 5
    };
}
