package com.gridnine.testing;


import java.util.List;

public class Main {
    public static void main(String[] args) {

        List<Flight> flights = FlightBuilder.createFlights();

        System.out.println("ВСЕ ПЕРЕЛЁТЫ:");
        flights.forEach(System.out::println);
        System.out.println();

        // 1. Исключить перелёты с вылетом до текущего момента времени
        List<Flight> filtered1 = FlightFilterService.filterFlights(
                flights, new DepartureBeforeNowFilter());
        FlightFilterService.printFlights(
                "1. Перелёты после текущего времени", filtered1);

        // 2. Исключить перелёты с сегментами где дата прилёта раньше даты вылета
        List<Flight> filtered2 = FlightFilterService.filterFlights(
                flights, new ArrivalBeforeDepartureFilter());
        FlightFilterService.printFlights(
                "2. Перелёты без сегментов с прилётом раньше вылета", filtered2);

        // 3. Исключить перелёты где общее время на земле превышает 2 часа
        List<Flight> filtered3 = FlightFilterService.filterFlights(
                flights, new GroundTimeExceedsTwoHoursFilter());
        FlightFilterService.printFlights(
                "3. Перелёты с временем на земле <= 2 часов", filtered3);
    }
}