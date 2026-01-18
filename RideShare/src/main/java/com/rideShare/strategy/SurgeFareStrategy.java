package main.java.com.rideShare.strategy;

import main.java.com.rideShare.model.Ride;

public class SurgeFareStrategy extends DefaultFareStrategy {
    private final double demandSupplyRatioThreshold;
    private final double surgeMultiplier;
    private final SurgeSignalProvider surgeSignalProvider;

    public interface SurgeSignalProvider {
        double currentDemandSupplyRatio(); // e.g., demand/availableDrivers
    }

    public SurgeFareStrategy(double threshold, double multiplier, SurgeSignalProvider provider) {
        this.demandSupplyRatioThreshold = threshold;
        this.surgeMultiplier = multiplier;
        this.surgeSignalProvider = provider;
    }

    @Override
    public double calculateFare(Ride ride) {
        double base = super.calculateFare(ride);
        double ratio = surgeSignalProvider.currentDemandSupplyRatio();
        return ratio >= demandSupplyRatioThreshold ? round2(base * surgeMultiplier) : base;
    }
}

