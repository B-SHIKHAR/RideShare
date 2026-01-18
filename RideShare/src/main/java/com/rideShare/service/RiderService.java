package main.java.com.rideShare.service;

import java.util.Optional;

import main.java.com.rideShare.model.Location;
import main.java.com.rideShare.model.Rider;
import main.java.com.rideShare.repo.RiderRepository;

public class RiderService {
    private final RiderRepository repo;

    public RiderService(RiderRepository repo) { this.repo = repo; }

    public Rider registerRider(String id, String name, Location location) {
        Rider r = new Rider(id, name, location);
        repo.save(r);
        return r;
    }

    public Optional<Rider> getById(String id) { return repo.findById(id); }
}

