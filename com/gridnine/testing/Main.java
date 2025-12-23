package com.gridnine.testing;
import java.util.Arrays;
import java.util.List;


public class Main {
    public static void main(String[] args) {
        List<Flight> flights = FlightBuilder.createFlights();

        System.out.println("Все перелёты:");
        flights.forEach(flight -> System.out.println("  " + flight));

        System.out.println("\n1. Исключены перелёты с вылетом до текущего момента времени:");
        FlightFilter departureFilter = new DepartureBeforeNowFilter();
        List<Flight> filtered1 = departureFilter.filter(flights);
        filtered1.forEach(flight -> System.out.println("  " + flight));

        System.out.println("\n2. Исключены перелёты с сегментами, где дата прилёта раньше даты вылета:");
        FlightFilter arrivalBeforeDepartureFilter = new ArrivalBeforeDepartureFilter();
        List<Flight> filtered2 = arrivalBeforeDepartureFilter.filter(flights);
        filtered2.forEach(flight -> System.out.println("  " + flight));

        System.out.println("\n3. Исключены перелёты, где общее время на земле превышает 2 часа:");
        FlightFilter groundTimeFilter = new GroundTimeExceedsFilter(2);
        List<Flight> filtered3 = groundTimeFilter.filter(flights);
        filtered3.forEach(flight -> System.out.println("  " + flight));

        // Демонстрация работы с несколькими фильтрами
        System.out.println("\n4. Комбинированный фильтр (все три правила):");
        List<FlightFilter> combinedFilters = Arrays.asList(
                new DepartureBeforeNowFilter(),
                new ArrivalBeforeDepartureFilter(),
                new GroundTimeExceedsFilter(2)
        );
        FlightFilter combinedFilter = new CombinedFlightFilter(combinedFilters);
        List<Flight> filtered4 = combinedFilter.filter(flights);
        filtered4.forEach(flight -> System.out.println("  " + flight));
    }
}