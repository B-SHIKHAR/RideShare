package main.java.com.rideShare.model;

import java.time.Instant;

public class Ride {
    private final String id;
    private final Rider rider;
    private Driver driver;
    private double distanceKm;
    private RideStatus status;
    private final Instant requestedAt;
    private Instant assignedAt;
    private Instant completedAt;

    public Ride(String id, Rider rider, double distanceKm) {
        this.id = id;
        this.rider = rider;
        this.distanceKm = distanceKm;
        this.status = RideStatus.REQUESTED;
        this.requestedAt = Instant.now();
    }
    public String getId() { return id; }
    public Rider getRider() { return rider; }
    public Driver getDriver() { return driver; }
    public void setDriver(Driver driver) { this.driver = driver; }
    public double getDistanceKm() { return distanceKm; }
    public void setDistanceKm(double distanceKm) { this.distanceKm = distanceKm; }
    public RideStatus getStatus() { return status; }
    public void setStatus(RideStatus status) { this.status = status; }
    public Instant getRequestedAt() { return requestedAt; }
    public Instant getAssignedAt() { return assignedAt; }
    public void setAssignedAt(Instant assignedAt) { this.assignedAt = assignedAt; }
    public Instant getCompletedAt() { return completedAt; }
    public void setCompletedAt(Instant completedAt) { this.completedAt = completedAt; }

    @Override public String toString() {
        return "Ride{id='" + id + "', rider=" + rider.getName() +
               ", driver=" + (driver != null ? driver.getName() : "N/A") +
               ", distanceKm=" + distanceKm + ", status=" + status + "}";
    }
}

