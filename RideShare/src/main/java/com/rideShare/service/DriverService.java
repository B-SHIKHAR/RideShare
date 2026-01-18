package main.java.com.rideShare.service;

import java.util.List;
import java.util.Optional;

import main.java.com.rideShare.model.Driver;
import main.java.com.rideShare.model.Location;
import main.java.com.rideShare.model.VehicleType;
import main.java.com.rideShare.repo.DriverRepository;

public class DriverService {
    private final DriverRepository repo;

    public DriverService(DriverRepository repo) { this.repo = repo; }

    public Driver registerDriver(String id, String name, Location location, VehicleType vehicleType) {
        Driver d = new Driver(id, name, location, true, vehicleType);
        repo.save(d);
        return d;
    }

    public void updateAvailability(String driverId, boolean available) {
        repo.findById(driverId).ifPresent(d -> d.setAvailable(available));
    }

    public void updateLocation(String driverId, Location location) {
        repo.findById(driverId).ifPresent(d -> d.setCurrentLocation(location));
    }

    public Optional<Driver> getById(String id) { return repo.findById(id); }

    public List<Driver> listAvailableDrivers() { return repo.findAvailable(); }
}

