package main.java.com.rideShare.util;

import java.time.LocalTime;

public class TimeService {
    // Peak hours: 8–10 AM, 6–8 PM
    public boolean isPeakHour() {
        LocalTime now = LocalTime.now();
        return (now.isAfter(LocalTime.of(7,59)) && now.isBefore(LocalTime.of(10,1))) ||
               (now.isAfter(LocalTime.of(17,59)) && now.isBefore(LocalTime.of(20,1)));
    }
}

