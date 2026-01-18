package main.java.com.rideShare.strategy;

import java.util.List;

import main.java.com.rideShare.model.Driver;
import main.java.com.rideShare.model.Rider;

public interface RideMatchingStrategy {
    Driver findDriver(Rider rider, List<Driver> drivers);
}

