package com.gridnine.testing;


import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;
import java.util.function.Predicate;


class GroundTimeExceedsFilter extends AbstractFlightFilter {
    private final int maxGroundTimeHours;

    public GroundTimeExceedsFilter(int maxGroundTimeHours) {
        this.maxGroundTimeHours = maxGroundTimeHours;
    }

    @Override
    protected Predicate<Flight> getPredicate() {
        return flight -> {
            List<Segment> segments = flight.getSegments();
            if (segments.size() <= 1) {
                return true;
            }

            long totalGroundTimeMinutes = 0;
            for (int i = 0; i < segments.size() - 1; i++) {
                LocalDateTime currentArrival = segments.get(i).getArrivalDate();
                LocalDateTime nextDeparture = segments.get(i + 1).getDepartureDate();

                if (nextDeparture.isAfter(currentArrival)) {
                    totalGroundTimeMinutes += Duration.between(currentArrival, nextDeparture).toMinutes();
                }
            }

            return totalGroundTimeMinutes <= maxGroundTimeHours * 60;
        };
    }
}