package com.gridnine.testing;

import java.time.LocalDateTime;

public class DepartureBeforeNowFilter implements FlightFilter {

    @Override
    public boolean test(Flight flight) {
        LocalDateTime now = LocalDateTime.now();
        return flight.getSegments().get(0).getDepartureDate().isAfter(now);
    }
}
