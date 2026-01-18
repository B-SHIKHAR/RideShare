package main.java.com.rideShare.strategy;

import main.java.com.rideShare.model.Driver;
import main.java.com.rideShare.model.Ride;
import main.java.com.rideShare.model.VehicleType;

public class DefaultFareStrategy implements FareStrategy {
    // Base per‑km by vehicle type
    private static final double BIKE_RATE = 8.0;
    private static final double AUTO_RATE = 12.0;
    private static final double CAR_RATE  = 18.0;
    private static final double MIN_FARE  = 30.0;

    @Override
    public double calculateFare(Ride ride) {
        Driver d = ride.getDriver();
        VehicleType vt = d != null ? d.getVehicleType() : VehicleType.AUTO;
        double rate = switch (vt) {
            case BIKE -> BIKE_RATE;
            case AUTO -> AUTO_RATE;
            case CAR  -> CAR_RATE;
        };
        double fare = rate * Math.max(1.0, ride.getDistanceKm());
        return Math.max(MIN_FARE, round2(fare));
    }

    protected double round2(double v) { return Math.round(v * 100.0) / 100.0; }
}

