package main.java.com.rideShare.util;

import main.java.com.rideShare.model.Location;

public class GeoService {
    // Simple Haversine approximation
    public double distanceKm(Location a, Location b) {
        double R = 6371.0;
        double dLat = Math.toRadians(b.getLat() - a.getLat());
        double dLon = Math.toRadians(b.getLon() - a.getLon());
        double lat1 = Math.toRadians(a.getLat());
        double lat2 = Math.toRadians(b.getLat());
        double h = Math.sin(dLat/2)*Math.sin(dLat/2) +
                   Math.cos(lat1)*Math.cos(lat2) *
                   Math.sin(dLon/2)*Math.sin(dLon/2);
        double c = 2 * Math.atan2(Math.sqrt(h), Math.sqrt(1-h));
        return R * c;
    }
}

