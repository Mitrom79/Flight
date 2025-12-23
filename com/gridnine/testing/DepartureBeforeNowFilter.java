package com.gridnine.testing;


import java.time.LocalDateTime;
import java.util.function.Predicate;


class DepartureBeforeNowFilter extends AbstractFlightFilter {
    @Override
    protected Predicate<Flight> getPredicate() {
        return flight -> flight.getSegments().stream()
                .allMatch(segment -> segment.getDepartureDate().isAfter(LocalDateTime.now()));
    }
}
