package main.java.com.rideShare.model;

public class Driver {
    private final String id;
    private final String name;
    private Location currentLocation;
    private boolean available;
    private final VehicleType vehicleType;
    private int activeRideCount;

    public Driver(String id, String name, Location currentLocation, boolean available, VehicleType vehicleType) {
        this.id = id;
        this.name = name;
        this.currentLocation = currentLocation;
        this.available = available;
        this.vehicleType = vehicleType;
        this.activeRideCount = 0;
    }
    public String getId() { return id; }
    public String getName() { return name; }
    public Location getCurrentLocation() { return currentLocation; }
    public void setCurrentLocation(Location currentLocation) { this.currentLocation = currentLocation; }
    public boolean isAvailable() { return available; }
    public void setAvailable(boolean available) { this.available = available; }
    public VehicleType getVehicleType() { return vehicleType; }
    public int getActiveRideCount() { return activeRideCount; }
    public void incrementActiveRide() { activeRideCount++; }
    public void decrementActiveRide() { if (activeRideCount > 0) activeRideCount--; }

    @Override public String toString() {
        return "Driver{id='" + id + "', name='" + name + "', loc=" + currentLocation +
               ", available=" + available + ", vehicleType=" + vehicleType + "}";
    }
}

