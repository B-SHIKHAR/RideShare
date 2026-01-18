package main.java.com.rideShare.strategy;

import main.java.com.rideShare.model.Ride;
import main.java.com.rideShare.util.TimeService;

public class PeakHourFareStrategy extends DefaultFareStrategy {
    private final TimeService timeService;
    private final double peakMultiplier;

    public PeakHourFareStrategy(TimeService timeService, double peakMultiplier) {
        this.timeService = timeService;
        this.peakMultiplier = peakMultiplier;
    }

    @Override
    public double calculateFare(Ride ride) {
        double base = super.calculateFare(ride);
        return timeService.isPeakHour() ? round2(base * peakMultiplier) : base;
    }
}

