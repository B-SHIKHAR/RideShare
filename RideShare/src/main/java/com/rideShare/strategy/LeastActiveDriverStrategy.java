package main.java.com.rideShare.strategy;

import java.util.Comparator;
import java.util.List;

import main.java.com.rideShare.model.Driver;
import main.java.com.rideShare.model.Rider;

public class LeastActiveDriverStrategy implements RideMatchingStrategy {
    @Override
    public Driver findDriver(Rider rider, List<Driver> drivers) {
        return drivers.stream()
                .min(Comparator.comparingInt(Driver::getActiveRideCount))
                .orElse(null);
    }
}

