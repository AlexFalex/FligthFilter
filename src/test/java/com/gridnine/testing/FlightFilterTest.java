package com.gridnine.testing;

import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class FlightFilterTest {

    @Test
    void testDepartureBeforeNowFilter() {
        // Given
        LocalDateTime now = LocalDateTime.now();
        Flight pastFlight = createFlight(now.minusHours(2), now.minusHours(1));
        Flight futureFlight = createFlight(now.plusHours(1), now.plusHours(2));

        List<Flight> flights = Arrays.asList(pastFlight, futureFlight);
        FlightFilter filter = new DepartureBeforeNowFilter();

        // When
        List<Flight> result = filter.filter(flights);

        // Then
        assertEquals(1, result.size());
        assertTrue(result.contains(futureFlight));
        assertFalse(result.contains(pastFlight));
    }

    @Test
    void testArrivalBeforeDepartureFilter() {
        // Given
        LocalDateTime now = LocalDateTime.now();
        Flight validFlight = createFlight(now, now.plusHours(2));
        Flight invalidFlight = createFlight(now.plusHours(1), now); // arrival before departure

        List<Flight> flights = Arrays.asList(validFlight, invalidFlight);
        FlightFilter filter = new ArrivalBeforeDepartureFilter();

        // When
        List<Flight> result = filter.filter(flights);

        // Then
        assertEquals(1, result.size());
        assertTrue(result.contains(validFlight));
        assertFalse(result.contains(invalidFlight));
    }

    @Test
    void testArrivalBeforeDepartureFilterWithMultipleSegments() {
        // Given
        LocalDateTime now = LocalDateTime.now();
        // Valid multi-segment flight
        Flight validMultiSegment = createFlight(
                now, now.plusHours(1),
                now.plusHours(2), now.plusHours(3)
        );
        // Invalid multi-segment flight (one segment has arrival before departure)
        Flight invalidMultiSegment = createFlight(
                now, now.plusHours(1),
                now.plusHours(3), now.plusHours(2) // invalid segment
        );

        List<Flight> flights = Arrays.asList(validMultiSegment, invalidMultiSegment);
        FlightFilter filter = new ArrivalBeforeDepartureFilter();

        // When
        List<Flight> result = filter.filter(flights);

        // Then
        assertEquals(1, result.size());
        assertTrue(result.contains(validMultiSegment));
        assertFalse(result.contains(invalidMultiSegment));
    }

    @Test
    void testGroundTimeExceedsTwoHoursFilter_SingleSegment() {
        // Given
        LocalDateTime now = LocalDateTime.now();
        Flight singleSegmentFlight = createFlight(now, now.plusHours(2));

        List<Flight> flights = List.of(singleSegmentFlight);
        FlightFilter filter = new GroundTimeExceedsTwoHoursFilter();

        // When
        List<Flight> result = filter.filter(flights);

        // Then
        assertEquals(1, result.size()); // Single segment flights should always pass
        assertTrue(result.contains(singleSegmentFlight));
    }

    @Test
    void testGroundTimeExceedsTwoHoursFilter_ValidMultiSegment() {
        // Given
        LocalDateTime now = LocalDateTime.now();
        // Flight with 1 hour ground time
        Flight validFlight = createFlight(
                now, now.plusHours(1),           // segment 1
                now.plusHours(2), now.plusHours(3) // segment 2 (1 hour ground time)
        );

        List<Flight> flights = List.of(validFlight);
        FlightFilter filter = new GroundTimeExceedsTwoHoursFilter();

        // When
        List<Flight> result = filter.filter(flights);

        // Then
        assertEquals(1, result.size());
        assertTrue(result.contains(validFlight));
    }

    @Test
    void testGroundTimeExceedsTwoHoursFilter_InvalidMultiSegment() {
        // Given
        LocalDateTime now = LocalDateTime.now();
        // Flight with 3 hours ground time (exceeds 2 hours)
        Flight invalidFlight = createFlight(
                now, now.plusHours(1),           // segment 1
                now.plusHours(4), now.plusHours(5) // segment 2 (3 hours ground time)
        );

        List<Flight> flights = List.of(invalidFlight);
        FlightFilter filter = new GroundTimeExceedsTwoHoursFilter();

        // When
        List<Flight> result = filter.filter(flights);

        // Then
        assertEquals(0, result.size());
    }

    @Test
    void testGroundTimeExceedsTwoHoursFilter_ThreeSegments() {
        // Given
        LocalDateTime now = LocalDateTime.now();
        // Flight with three segments: 1h + 1h ground time = 2h total (should pass)
        Flight validFlight = createFlight(
                now, now.plusHours(1),           // segment 1
                now.plusHours(2), now.plusHours(3), // segment 2 (1h ground time)
                now.plusHours(4), now.plusHours(5)  // segment 3 (1h ground time)
        );

        List<Flight> flights = List.of(validFlight);
        FlightFilter filter = new GroundTimeExceedsTwoHoursFilter();

        // When
        List<Flight> result = filter.filter(flights);

        // Then
        assertEquals(1, result.size()); // Total ground time = 2h, should pass
    }

    @Test
    void testFlightFilterService() {
        // Given
        LocalDateTime now = LocalDateTime.now();
        Flight validFlight = createFlight(now.plusHours(1), now.plusHours(2));
        Flight invalidFlight = createFlight(now.minusHours(1), now);

        List<Flight> flights = Arrays.asList(validFlight, invalidFlight);
        FlightFilter filter = new DepartureBeforeNowFilter();

        // When
        List<Flight> result = FlightFilterService.filterFlights(flights, filter);

        // Then
        assertEquals(1, result.size());
        assertTrue(result.contains(validFlight));
    }

    @Test
    void testFlightBuilderCreatesCorrectNumberOfFlights() {
        // When
        List<Flight> flights = FlightBuilder.createFlights();

        // Then
        assertEquals(6, flights.size());
    }

    @Test
    void testFlightSegments() {
        // Given
        LocalDateTime dep1 = LocalDateTime.now();
        LocalDateTime arr1 = dep1.plusHours(1);
        LocalDateTime dep2 = arr1.plusHours(1);
        LocalDateTime arr2 = dep2.plusHours(1);

        Flight flight = createFlight(dep1, arr1, dep2, arr2);

        // When
        List<Segment> segments = flight.getSegments();

        // Then
        assertEquals(2, segments.size());
        assertEquals(dep1, segments.get(0).getDepartureDate());
        assertEquals(arr1, segments.get(0).getArrivalDate());
        assertEquals(dep2, segments.get(1).getDepartureDate());
        assertEquals(arr2, segments.get(1).getArrivalDate());
    }

    @Test
    void testSegmentValidation() {
        LocalDateTime now = LocalDateTime.now();

        // Should not throw exception
        Segment validSegment = new Segment(now, now.plusHours(1));
        assertNotNull(validSegment);

        // Should throw exception for null dates
        assertThrows(NullPointerException.class, () -> {
            new Segment(null, now);
        });

        assertThrows(NullPointerException.class, () -> {
            new Segment(now, null);
        });
    }

    // Helper method to create flights for testing
    private Flight createFlight(LocalDateTime... dates) {
        if (dates.length % 2 != 0) {
            throw new IllegalArgumentException("Even number of dates required");
        }

        java.util.List<Segment> segments = new java.util.ArrayList<>();
        for (int i = 0; i < dates.length; i += 2) {
            segments.add(new Segment(dates[i], dates[i + 1]));
        }
        return new Flight(segments);
    }

}