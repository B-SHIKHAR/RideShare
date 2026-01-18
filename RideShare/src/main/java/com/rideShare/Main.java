package main.java.com.rideShare;

import java.util.List;
import java.util.Optional;
import java.util.Scanner;
import java.util.UUID;

import main.java.com.rideShare.exception.NoDriverAvailableException;
import main.java.com.rideShare.model.Driver;
import main.java.com.rideShare.model.Location;
import main.java.com.rideShare.model.Ride;
import main.java.com.rideShare.model.RideStatus;
import main.java.com.rideShare.model.Rider;
import main.java.com.rideShare.model.VehicleType;
import main.java.com.rideShare.repo.DriverRepository;
import main.java.com.rideShare.repo.FareReceiptRepository;
import main.java.com.rideShare.repo.RideRepository;
import main.java.com.rideShare.repo.RiderRepository;
import main.java.com.rideShare.service.DriverService;
import main.java.com.rideShare.service.RideHistoryService;
import main.java.com.rideShare.service.RideService;
import main.java.com.rideShare.service.RiderService;
import main.java.com.rideShare.strategy.FareStrategy;
import main.java.com.rideShare.strategy.NearestDriverStrategy;
import main.java.com.rideShare.strategy.PeakHourFareStrategy;
import main.java.com.rideShare.strategy.RideMatchingStrategy;
import main.java.com.rideShare.strategy.SurgeFareStrategy;
import main.java.com.rideShare.util.GeoService;
import main.java.com.rideShare.util.NotificationService;
import main.java.com.rideShare.util.TimeService;

public class Main {
    public static void main(String[] args) {
        // Utilities
        GeoService geoService = new GeoService();
        NotificationService notificationService = new NotificationService();
        TimeService timeService = new TimeService();

        // Repositories
        RiderRepository riderRepo = new RiderRepository();
        DriverRepository driverRepo = new DriverRepository();
        RideRepository rideRepo = new RideRepository();
        FareReceiptRepository receiptRepo = new FareReceiptRepository();

        // Services
        RiderService riderService = new RiderService(riderRepo);
        DriverService driverService = new DriverService(driverRepo);

        // Strategies (choose any)
        RideMatchingStrategy matchingStrategy = new NearestDriverStrategy(geoService);
       // FareStrategy baseFare = new DefaultFareStrategy();
        FareStrategy peakFare = new PeakHourFareStrategy(timeService, 1.25);

        // Optional surge strategy composition (wrap peak with surge or vice versa)
        SurgeFareStrategy.SurgeSignalProvider provider = () -> {
            double demand = rideRepo.findAll().stream().filter(r -> r.getStatus() == RideStatus.REQUESTED).count();
            double supply = driverService.listAvailableDrivers().size();
            return supply == 0 ? Double.POSITIVE_INFINITY : demand / supply;
        };
        FareStrategy surgeFare = new SurgeFareStrategy(1.0, 1.5, provider); // if demand >= supply, apply 1.5x

        // Choose final fare strategy (compose simply by chaining—apply peak then surge)
        FareStrategy finalFareStrategy = ride -> surgeFare.calculateFare(new RideProxy(ride, peakFare.calculateFare(ride)));

        // Ride service & history
        RideService rideService = new RideService(rideRepo, receiptRepo, driverService, matchingStrategy, finalFareStrategy, notificationService);
        RideHistoryService historyService = new RideHistoryService(rideRepo, receiptRepo);

        // Seed some drivers for demo
        driverService.registerDriver("D1", "Anita", new Location(12.9716, 77.5946), VehicleType.CAR);
        driverService.registerDriver("D2", "Ravi", new Location(12.9352, 77.6245), VehicleType.AUTO);
        driverService.registerDriver("D3", "Meera", new Location(12.9980, 77.5920), VehicleType.BIKE);

        Scanner sc = new Scanner(System.in);
        boolean running = true;
        while (running) {
            printMenu();
            String choice = sc.nextLine().trim();
            try {
                switch (choice) {
                    case "1" -> {
                        System.out.print("Rider name: ");
                        String name = sc.nextLine().trim();
                        Location loc = readLocation(sc);
                        String id = "R" + UUID.randomUUID().toString().substring(0, 6);
                        Rider r = riderService.registerRider(id, name, loc);
                        System.out.println("Added rider: " + r);
                    }
                    case "2" -> {
                        System.out.print("Driver name: ");
                        String name = sc.nextLine().trim();
                        Location loc = readLocation(sc);
                        VehicleType vt = readVehicleType(sc);
                        String id = "D" + UUID.randomUUID().toString().substring(0, 6);
                        Driver d = driverService.registerDriver(id, name, loc, vt);
                        System.out.println("Added driver: " + d);
                    }
                    case "3" -> {
                        List<Driver> drivers = driverService.listAvailableDrivers();
                        System.out.println("Available drivers:");
                        drivers.forEach(System.out::println);
                    }
                    case "4" -> {
                        System.out.print("Rider ID: ");
                        String riderId = sc.nextLine().trim();
                        Optional<Rider> riderOpt = riderService.getById(riderId);
                        if (riderOpt.isEmpty()) { System.out.println("Invalid rider ID."); break; }
                        System.out.print("Estimated distance (km): ");
                        double dist = Double.parseDouble(sc.nextLine().trim());
                        String rideId = "RID" + UUID.randomUUID().toString().substring(0, 6);
                        Ride ride = rideService.requestRide(rideId, riderOpt.get(), dist);
                        System.out.println("Ride requested: " + ride);
                        try {
                            rideService.assignDriver(rideId);
                            System.out.println("Driver assigned: " + rideService.getRide(rideId).get());
                        } catch (NoDriverAvailableException e) {
                            System.out.println(e.getMessage());
                        }
                    }
                    case "5" -> {
                        System.out.print("Ride ID: ");
                        String rideId = sc.nextLine().trim();
                        var receipt = rideService.completeRide(rideId);
                        System.out.println("Ride completed. Receipt: " + receipt);
                    }
                    case "6" -> {
                        System.out.println("All rides:");
                        historyService.allRides().forEach(System.out::println);
                    }
                    case "7" -> running = false;
                    default -> System.out.println("Invalid option.");
                }
            } catch (Exception e) {
                System.out.println("Error: " + e.getMessage());
            }
            System.out.println();
        }
        System.out.println("Goodbye!");
    }

    private static void printMenu() {
        System.out.println("""
                === RideShare Console ===
                1. Add Rider
                2. Add Driver
                3. View Available Drivers
                4. Request Ride
                5. Complete Ride
                6. View Rides
                7. Exit
                Choose: """);
    }

    private static Location readLocation(Scanner sc) {
        System.out.print("Latitude: ");
        double lat = Double.parseDouble(sc.nextLine().trim());
        System.out.print("Longitude: ");
        double lon = Double.parseDouble(sc.nextLine().trim());
        return new Location(lat, lon);
    }

    private static VehicleType readVehicleType(Scanner sc) {
        System.out.print("Vehicle type (BIKE/AUTO/CAR): ");
        return VehicleType.valueOf(sc.nextLine().trim().toUpperCase());
    }

    // Simple proxy to allow chaining strategies without changing interfaces
    private static class RideProxy extends Ride {
        private final double overriddenFareBase;

        public RideProxy(Ride original, double overriddenFareBase) {
            super(original.getId(), original.getRider(), original.getDistanceKm());
            setDriver(original.getDriver());
            setStatus(original.getStatus());
            this.overriddenFareBase = overriddenFareBase;
        }
        @Override public double getDistanceKm() {
            // Trick: return overridden base as "distance" so next strategy multiplies it
            // Alternatively, compose strategies explicitly; kept simple for console demo.
            return overriddenFareBase;
        }
    }
}

