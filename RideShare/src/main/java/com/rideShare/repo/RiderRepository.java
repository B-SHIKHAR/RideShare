package main.java.com.rideShare.repo;

import java.util.*;

import main.java.com.rideShare.model.Rider;

public class RiderRepository {
    private final Map<String, Rider> store = new HashMap<>();
    public void save(Rider rider) { store.put(rider.getId(), rider); }
    public Optional<Rider> findById(String id) { return Optional.ofNullable(store.get(id)); }
    public Collection<Rider> findAll() { return store.values(); }
}

