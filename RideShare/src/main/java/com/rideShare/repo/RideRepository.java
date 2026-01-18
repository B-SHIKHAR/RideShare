package main.java.com.rideShare.repo;

import java.util.*;

import main.java.com.rideShare.model.Ride;

public class RideRepository {
    private final Map<String, Ride> store = new HashMap<>();
    public void save(Ride ride) { store.put(ride.getId(), ride); }
    public Optional<Ride> findById(String id) { return Optional.ofNullable(store.get(id)); }
    public Collection<Ride> findAll() { return store.values(); }
}

