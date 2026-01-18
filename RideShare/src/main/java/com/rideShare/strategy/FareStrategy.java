package main.java.com.rideShare.strategy;

import main.java.com.rideShare.model.Ride;

public interface FareStrategy {
    double calculateFare(Ride ride);
}

