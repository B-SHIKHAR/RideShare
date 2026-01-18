package main.java.com.rideShare.repo;

import java.util.*;

import main.java.com.rideShare.model.Driver;

public class DriverRepository {
    private final Map<String, Driver> store = new HashMap<>();
    public void save(Driver driver) { store.put(driver.getId(), driver); }
    public Optional<Driver> findById(String id) { return Optional.ofNullable(store.get(id)); }
    public Collection<Driver> findAll() { return store.values(); }
    public List<Driver> findAvailable() {
        List<Driver> list = new ArrayList<>();
        for (Driver d : store.values()) if (d.isAvailable()) list.add(d);
        return list;
    }
}

