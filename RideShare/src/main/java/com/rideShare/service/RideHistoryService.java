package main.java.com.rideShare.service;

import java.util.*;
import java.util.stream.Collectors;

import main.java.com.rideShare.model.FareReceipt;
import main.java.com.rideShare.model.Ride;
import main.java.com.rideShare.repo.FareReceiptRepository;
import main.java.com.rideShare.repo.RideRepository;

public class RideHistoryService {
    private final RideRepository rideRepo;
    private final FareReceiptRepository receiptRepo;

    public RideHistoryService(RideRepository rideRepo, FareReceiptRepository receiptRepo) {
        this.rideRepo = rideRepo; this.receiptRepo = receiptRepo;
    }

    public List<Ride> allRides() { return new ArrayList<>(rideRepo.findAll()); }

    public Optional<FareReceipt> receiptForRide(String rideId) { return receiptRepo.findByRideId(rideId); }

    public List<Ride> ridesByRider(String riderId) {
        return rideRepo.findAll().stream().filter(r -> r.getRider().getId().equals(riderId)).collect(Collectors.toList());
    }

    public List<Ride> ridesByDriver(String driverId) {
        return rideRepo.findAll().stream().filter(r -> r.getDriver() != null && r.getDriver().getId().equals(driverId)).collect(Collectors.toList());
    }
}

