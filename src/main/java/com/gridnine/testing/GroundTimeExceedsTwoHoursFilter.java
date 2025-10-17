package com.gridnine.testing;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;

public class GroundTimeExceedsTwoHoursFilter implements FlightFilter {

    @Override
    public boolean test(Flight flight) {
        List<Segment> segments = flight.getSegments();
        if (segments.size() <= 1) {
            return true;
        }
        long totalGroundTime = 0;
        for (int i = 0; i < segments.size() - 1; i++) {
            LocalDateTime currentArrival = segments.get(i).getArrivalDate();
            LocalDateTime nextDeparture = segments.get(i + 1).getDepartureDate();

            if (nextDeparture.isAfter(currentArrival)) {
                totalGroundTime += Duration.between(currentArrival, nextDeparture).toHours();
            }
        }
        return totalGroundTime <= 2;
    }
}
