package com.gridnine.testing;

import java.util.function.Predicate;


class ArrivalBeforeDepartureFilter extends AbstractFlightFilter {
    @Override
    protected Predicate<Flight> getPredicate() {
        return flight -> flight.getSegments().stream()
                .allMatch(segment -> segment.getArrivalDate().isAfter(segment.getDepartureDate()));
    }
}