package com.gridnine.testing;

import java.util.ArrayList;
import java.util.List;


class CombinedFlightFilter implements FlightFilter {
    private final List<FlightFilter> filters;

    public CombinedFlightFilter(List<FlightFilter> filters) {
        this.filters = new ArrayList<>(filters);
    }

    @Override
    public List<Flight> filter(List<Flight> flights) {
        List<Flight> result = new ArrayList<>(flights);
        for (FlightFilter filter : filters) {
            result = filter.filter(result);
        }
        return result;
    }
}
