package com.gridnine.testing;

import java.util.List;

public class FlightFilterService {

    public static List<Flight> filterFlights(List<Flight> flights, FlightFilter filter) {
        return filter.filter(flights);
    }

    public static void printFlights(String title, List<Flight> flights) {
        System.out.println("=== " + title + " ===");
        if (flights.isEmpty()) {
            System.out.println("Нет перелетов, соответствующих условию");
        } else {
            flights.forEach(System.out::println);
        }
        System.out.println();
    }
}
