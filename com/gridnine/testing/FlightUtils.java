package com.gridnine.testing;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;


class FlightUtils {


    public static long calculateTotalGroundTimeMinutes(Flight flight) {
        List<Segment> segments = flight.getSegments();
        if (segments.size() <= 1) {
            return 0;
        }

        long totalGroundTime = 0;
        for (int i = 0; i < segments.size() - 1; i++) {
            LocalDateTime currentArrival = segments.get(i).getArrivalDate();
            LocalDateTime nextDeparture = segments.get(i + 1).getDepartureDate();

            if (nextDeparture.isAfter(currentArrival)) {
                totalGroundTime += Duration.between(currentArrival, nextDeparture).toMinutes();
            }
        }
        return totalGroundTime;
    }


    public static boolean hasDepartureInPast(Flight flight) {
        return flight.getSegments().stream()
                .anyMatch(segment -> segment.getDepartureDate().isBefore(LocalDateTime.now()));
    }


    public static boolean hasArrivalBeforeDeparture(Flight flight) {
        return flight.getSegments().stream()
                .anyMatch(segment -> segment.getArrivalDate().isBefore(segment.getDepartureDate()));
    }
}
