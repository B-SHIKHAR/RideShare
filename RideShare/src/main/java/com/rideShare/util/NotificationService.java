package main.java.com.rideShare.util;

public class NotificationService {
    public void notifyRider(String riderId, String message) {
        System.out.println("[Notify Rider " + riderId + "] " + message);
    }
    public void notifyDriver(String driverId, String message) {
        System.out.println("[Notify Driver " + driverId + "] " + message);
    }
}

