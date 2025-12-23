package com.gridnine.testing;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;


public class FlightFilterTest {

    public static void main(String[] args) {
        System.out.println("Запуск тестов...\n");

        testDepartureBeforeNowFilter();
        testArrivalBeforeDepartureFilter();
        testGroundTimeExceedsFilter();
        testFlightUtils();
        testCombinedFilter();

        System.out.println("\nВсе тесты завершены!");
    }

    static void testDepartureBeforeNowFilter() {
        System.out.print("Тест DepartureBeforeNowFilter: ");
        // Создаем тестовый перелёт с вылетом в прошлом
        LocalDateTime past = LocalDateTime.now().minusDays(1);
        LocalDateTime future = LocalDateTime.now().plusDays(1);
        Flight pastFlight = new Flight(Arrays.asList(new Segment(past, future)));
        Flight futureFlight = new Flight(Arrays.asList(new Segment(future, future.plusHours(2))));

        List<Flight> flights = Arrays.asList(pastFlight, futureFlight);
        FlightFilter filter = new DepartureBeforeNowFilter();

        List<Flight> result = filter.filter(flights);

        if (result.size() == 1 && result.get(0) == futureFlight) {
            System.out.println("ПРОЙДЕН ✓");
        } else {
            System.out.println("ПРОВАЛЕН ✗");
        }
    }

    static void testArrivalBeforeDepartureFilter() {
        System.out.print("Тест ArrivalBeforeDepartureFilter: ");
        // Создаем тестовый перелёт с прилётом раньше вылета
        LocalDateTime now = LocalDateTime.now();
        Flight invalidFlight = new Flight(Arrays.asList(new Segment(now.plusHours(2), now)));
        Flight validFlight = new Flight(Arrays.asList(new Segment(now, now.plusHours(2))));

        List<Flight> flights = Arrays.asList(invalidFlight, validFlight);
        FlightFilter filter = new ArrivalBeforeDepartureFilter();

        List<Flight> result = filter.filter(flights);

        if (result.size() == 1 && result.get(0) == validFlight) {
            System.out.println("ПРОЙДЕН ✓");
        } else {
            System.out.println("ПРОВАЛЕН ✗");
        }
    }

    static void testGroundTimeExceedsFilter() {
        System.out.print("Тест GroundTimeExceedsFilter: ");
        LocalDateTime now = LocalDateTime.now();

        // Перелёт с более чем 2 часами на земле
        Flight longGroundTimeFlight = new Flight(Arrays.asList(
                new Segment(now, now.plusHours(1)),
                new Segment(now.plusHours(4), now.plusHours(5)) // 3 часа на земле
        ));

        // Перелёт с менее чем 2 часами на земле
        Flight shortGroundTimeFlight = new Flight(Arrays.asList(
                new Segment(now, now.plusHours(1)),
                new Segment(now.plusHours(1).plusMinutes(30), now.plusHours(2)) // 30 минут на земле
        ));

        List<Flight> flights = Arrays.asList(longGroundTimeFlight, shortGroundTimeFlight);
        FlightFilter filter = new GroundTimeExceedsFilter(2);

        List<Flight> result = filter.filter(flights);

        if (result.size() == 1 && result.get(0) == shortGroundTimeFlight) {
            System.out.println("ПРОЙДЕН ✓");
        } else {
            System.out.println("ПРОВАЛЕН ✗");
        }
    }

    static void testFlightUtils() {
        System.out.print("Тест FlightUtils: ");
        LocalDateTime now = LocalDateTime.now();

        Flight flight = new Flight(Arrays.asList(
                new Segment(now, now.plusHours(1)),
                new Segment(now.plusHours(3), now.plusHours(4)),
                new Segment(now.plusHours(5), now.plusHours(6))
        ));

        long groundTime = FlightUtils.calculateTotalGroundTimeMinutes(flight);

        // Рассчитаем вручную:
        // Между первым и вторым сегментом: 2 часа (прибытие в now+1h, вылет в now+3h) = 120 минут
        // Между вторым и третьим сегментом: 1 час (прибытие в now+4h, вылет в now+5h) = 60 минут
        // Итого: 120 + 60 = 180 минут (3 часа)

        boolean hasPastDeparture = FlightUtils.hasDepartureInPast(flight);
        boolean hasArrivalBeforeDeparture = FlightUtils.hasArrivalBeforeDeparture(flight);

        if (groundTime == 180 && !hasPastDeparture && !hasArrivalBeforeDeparture) {
            System.out.println("ПРОЙДЕН ✓");
        } else {
            System.out.println("ПРОВАЛЕН ✗ (groundTime=" + groundTime +
                    ", ожидается 180" +
                    ", hasPastDeparture=" + hasPastDeparture +
                    ", hasArrivalBeforeDeparture=" + hasArrivalBeforeDeparture + ")");
        }
    }

    static void testCombinedFilter() {
        System.out.print("Тест CombinedFilter: ");
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime past = now.minusDays(1);

        // Создаем различные перелёты
        Flight flight1 = new Flight(Arrays.asList(new Segment(past, now))); // вылет в прошлом
        Flight flight2 = new Flight(Arrays.asList(new Segment(now, past))); // прилёт раньше вылета
        Flight flight3 = new Flight(Arrays.asList( // много времени на земле
                new Segment(now, now.plusHours(1)),
                new Segment(now.plusHours(4), now.plusHours(5))
        ));
        Flight flight4 = new Flight(Arrays.asList( // валидный перелёт
                new Segment(now.plusHours(1), now.plusHours(2)),
                new Segment(now.plusHours(2).plusMinutes(30), now.plusHours(3))
        ));

        List<Flight> flights = Arrays.asList(flight1, flight2, flight3, flight4);

        List<FlightFilter> filters = Arrays.asList(
                new DepartureBeforeNowFilter(),
                new ArrivalBeforeDepartureFilter(),
                new GroundTimeExceedsFilter(2)
        );

        FlightFilter combinedFilter = new CombinedFlightFilter(filters);
        List<Flight> result = combinedFilter.filter(flights);

        if (result.size() == 1 && result.get(0) == flight4) {
            System.out.println("ПРОЙДЕН ✓");
        } else {
            System.out.println("ПРОВАЛЕН ✗ (size=" + result.size() + ")");
        }
    }
}
