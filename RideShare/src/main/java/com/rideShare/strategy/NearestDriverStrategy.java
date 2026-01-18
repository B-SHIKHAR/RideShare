package main.java.com.rideShare.strategy;

import java.util.Comparator;
import java.util.List;

import main.java.com.rideShare.model.Driver;
import main.java.com.rideShare.model.Location;
import main.java.com.rideShare.model.Rider;
import main.java.com.rideShare.util.GeoService;

public class NearestDriverStrategy implements RideMatchingStrategy {
    private final GeoService geoService;

    public NearestDriverStrategy(GeoService geoService) {
        this.geoService = geoService;
    }

    @Override
    public Driver findDriver(Rider rider, List<Driver> drivers) {
        Location riderLoc = rider.getLocation();
        return drivers.stream()
                .min(Comparator.comparingDouble(d -> geoService.distanceKm(riderLoc, d.getCurrentLocation())))
                .orElse(null);
    }
}

