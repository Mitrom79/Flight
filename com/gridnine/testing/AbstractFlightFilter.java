package com.gridnine.testing;

import java.util.function.Predicate;
import java.util.List;


abstract class AbstractFlightFilter implements FlightFilter {
    protected abstract Predicate<Flight> getPredicate();

    @Override
    public List<Flight> filter(List<Flight> flights) {
        return filter(flights, getPredicate());
    }
}