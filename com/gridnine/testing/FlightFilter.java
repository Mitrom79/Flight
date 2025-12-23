package com.gridnine.testing;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Predicate;


interface FlightFilter {
    List<Flight> filter(List<Flight> flights);

    default List<Flight> filter(List<Flight> flights, Predicate<Flight> predicate) {
        List<Flight> result = new ArrayList<>();
        for (Flight flight : flights) {
            if (predicate.test(flight)) {
                result.add(flight);
            }
        }
        return result;
    }
}
