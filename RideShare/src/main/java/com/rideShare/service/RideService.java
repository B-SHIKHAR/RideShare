package main.java.com.rideShare.service;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

import main.java.com.rideShare.exception.InvalidRideStatusException;
import main.java.com.rideShare.exception.NoDriverAvailableException;
import main.java.com.rideShare.model.Driver;
import main.java.com.rideShare.model.FareReceipt;
import main.java.com.rideShare.model.Ride;
import main.java.com.rideShare.model.RideStatus;
import main.java.com.rideShare.model.Rider;
import main.java.com.rideShare.repo.FareReceiptRepository;
import main.java.com.rideShare.repo.RideRepository;
import main.java.com.rideShare.strategy.FareStrategy;
import main.java.com.rideShare.strategy.RideMatchingStrategy;
import main.java.com.rideShare.util.NotificationService;

public class RideService {
    private final RideRepository rideRepo;
    private final FareReceiptRepository receiptRepo;
    private final DriverService driverService;
    private final RideMatchingStrategy matchingStrategy;
    private final FareStrategy fareStrategy;
    private final NotificationService notificationService;

    public RideService(RideRepository rideRepo,
                       FareReceiptRepository receiptRepo,
                       DriverService driverService,
                       RideMatchingStrategy matchingStrategy,
                       FareStrategy fareStrategy,
                       NotificationService notificationService) {
        this.rideRepo = rideRepo;
        this.receiptRepo = receiptRepo;
        this.driverService = driverService;
        this.matchingStrategy = matchingStrategy;
        this.fareStrategy = fareStrategy;
        this.notificationService = notificationService;
    }

    public Ride requestRide(String rideId, Rider rider, double distanceKm) {
        Ride ride = new Ride(rideId, rider, distanceKm);
        rideRepo.save(ride);
        return ride;
    }

    public Ride assignDriver(String rideId) {
        Ride ride = getRideOrThrow(rideId);
        if (ride.getStatus() != RideStatus.REQUESTED) {
            throw new InvalidRideStatusException("Ride " + rideId + " is not in REQUESTED state.");
        }
        List<Driver> available = driverService.listAvailableDrivers();
        Driver chosen = matchingStrategy.findDriver(ride.getRider(), available);
        if (chosen == null) throw new NoDriverAvailableException("No available drivers for ride " + rideId);

        // Update ride and driver state
        ride.setDriver(chosen);
        ride.setStatus(RideStatus.ASSIGNED);
        ride.setAssignedAt(Instant.now());
        chosen.setAvailable(false);
        chosen.incrementActiveRide();

        notificationService.notifyRider(ride.getRider().getId(),
                "Driver " + chosen.getName() + " assigned to your ride " + rideId);
        notificationService.notifyDriver(chosen.getId(),
                "You have been assigned to ride " + rideId);

        return ride;
    }

    public FareReceipt completeRide(String rideId) {
        Ride ride = getRideOrThrow(rideId);
        if (ride.getStatus() != RideStatus.ASSIGNED) {
            throw new InvalidRideStatusException("Ride " + rideId + " must be ASSIGNED to complete.");
        }
        ride.setStatus(RideStatus.COMPLETED);
        ride.setCompletedAt(Instant.now());

        // Calculate fare
        double amount = fareStrategy.calculateFare(ride);
        FareReceipt receipt = new FareReceipt(ride.getId(), amount, Instant.now());
        receiptRepo.save(receipt);

        // Free driver
        Driver d = ride.getDriver();
        if (d != null) {
            d.decrementActiveRide();
            d.setAvailable(true);
            notificationService.notifyDriver(d.getId(), "Ride " + rideId + " completed. Fare: ₹" + amount);
        }
        notificationService.notifyRider(ride.getRider().getId(), "Ride " + rideId + " completed. Fare: ₹" + amount);

        return receipt;
    }

    public void cancelRide(String rideId) {
        Ride ride = getRideOrThrow(rideId);
        if (ride.getStatus() == RideStatus.COMPLETED) {
            throw new InvalidRideStatusException("Completed ride cannot be cancelled.");
        }
        ride.setStatus(RideStatus.CANCELLED);
        Driver d = ride.getDriver();
        if (d != null) {
            d.decrementActiveRide();
            d.setAvailable(true);
            notificationService.notifyDriver(d.getId(), "Ride " + rideId + " cancelled.");
        }
        notificationService.notifyRider(ride.getRider().getId(), "Ride " + rideId + " cancelled.");
    }

    public Optional<FareReceipt> receipt(String rideId) { return receiptRepo.findByRideId(rideId); }

    public Optional<Ride> getRide(String rideId) { return rideRepo.findById(rideId); }

    private Ride getRideOrThrow(String rideId) {
        return rideRepo.findById(rideId).orElseThrow(() -> new IllegalArgumentException("Ride not found: " + rideId));
    }
}

