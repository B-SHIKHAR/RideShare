package main.java.com.rideShare.repo;

import java.util.*;

import main.java.com.rideShare.model.FareReceipt;

public class FareReceiptRepository {
    private final Map<String, FareReceipt> store = new HashMap<>();
    public void save(FareReceipt receipt) { store.put(receipt.getRideId(), receipt); }
    public Optional<FareReceipt> findByRideId(String rideId) { return Optional.ofNullable(store.get(rideId)); }
    public Collection<FareReceipt> findAll() { return store.values(); }
}

