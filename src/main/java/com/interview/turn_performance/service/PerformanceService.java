package com.interview.turn_performance.service;


import com.interview.turn_performance.dto.AirportPerformance;
import com.interview.turn_performance.dto.AirportPerformanceDetail;
import com.interview.turn_performance.dto.DailyPerformance;
import com.interview.turn_performance.dto.Operation;
import com.interview.turn_performance.dto.PerformanceSummary;
import com.interview.turn_performance.dto.Turn;
import com.interview.turn_performance.entity.SlaDefinition;
import com.interview.turn_performance.entity.TurnEvent;
import com.interview.turn_performance.exception.UnknownAirportException;
import com.interview.turn_performance.repository.SlaDefinitionRepository;
import com.interview.turn_performance.repository.TurnEventRepository;
import java.time.Duration;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.TreeMap;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class PerformanceService {

    private static final String ARRIVAL = "aircraftArrival";
    private static final String DEPARTURE = "aircraftDeparture";
    private static final String STARTED = "STARTED";
    private static final String COMPLETED = "COMPLETED";
    private static final List<String> AIRPORT_CODES = List.of("LGW", "LTN", "MAN", "BRS", "AMS");

    private final TurnEventRepository turnEventRepository;
    private final SlaDefinitionRepository slaDefinitionRepository;


    public PerformanceSummary getPerformance(LocalDate from, LocalDate to) {
        final var airportPerformances = new ArrayList<AirportPerformance>();
        for (final var airportCode : AIRPORT_CODES) {
            final var performanceDetail = getPerformanceForAirport(airportCode, from, to);
            airportPerformances.add(new AirportPerformance(airportCode, performanceDetail.turnCount(), performanceDetail.averageTurnMinutes(),
                    performanceDetail.turnsMeetingSla(), performanceDetail.turnsMissingSla(), performanceDetail.slaCompliancePercentage(), performanceDetail.dailyPerformance()));
        }

        return new PerformanceSummary(from, to, airportPerformances);
    }


    public AirportPerformanceDetail getPerformanceForAirport(String airportCode, LocalDate from, LocalDate to) {
        final var arrivalEvents = turnEventRepository.findAllByAirportCodeAndEventTypeAndEventDateTimeBetweenOrderByEventDateTime(airportCode, ARRIVAL, from.atStartOfDay(), to.atTime(LocalTime.MAX));
        final var slaDefinition = slaDefinitionRepository.findByAirportCode(airportCode);

        if (slaDefinition == null) {
            throw new UnknownAirportException(airportCode);
        }

        final var eventsByFlight = getEventsByFlight(airportCode, arrivalEvents);
        final var turns = getTurnsFromFlightEvents(eventsByFlight, slaDefinition);

        final var turnsWithinSla = countMetSla(turns);
        final var dailyPerformance = turns.stream()
                .collect(Collectors.groupingBy(turn -> turn.arrivalDateTime().toLocalDate(), TreeMap::new, Collectors.toList()))
                .entrySet().stream()
                .map(day -> new DailyPerformance(day.getKey(), day.getValue().size(),
                        calculateAverageMinutes(day.getValue()), calculateSlaCompliance(day.getValue())))
                .toList();

        return new AirportPerformanceDetail(airportCode, from, to, turns.size(), calculateAverageMinutes(turns),
                turnsWithinSla, turns.size() - turnsWithinSla, calculateSlaCompliance(turns), dailyPerformance, turns);
    }

    private record FlightArrival(String flightNumber, LocalDateTime arrivalDateTime) {

    }

    private LinkedHashMap<FlightArrival, List<TurnEvent>> getEventsByFlight(final String airportCode, final List<TurnEvent> arrivalEvents) {
        // Flight numbers are reused, so a turn is identified by flight number and arrival time
        final var eventsByFlight = new LinkedHashMap<FlightArrival, List<TurnEvent>>();
        for (final var arrival : arrivalEvents) {
            // A full turn is 10 events: arrival, 4 operations x (STARTED, COMPLETED), departure
            //TODO: probably more to do here around ensuring we have a full turn - not sure what happens if there is incomplete turn data
            eventsByFlight.put(new FlightArrival(arrival.getFlightNumber(), arrival.getEventDateTime()), turnEventRepository
                    .findFirst10ByAirportCodeAndFlightNumberAndEventDateTimeGreaterThanEqualOrderByEventDateTime(
                            airportCode, arrival.getFlightNumber(), arrival.getEventDateTime()));
        }
        return eventsByFlight;
    }

    private List<Turn> getTurnsFromFlightEvents(LinkedHashMap<FlightArrival, List<TurnEvent>> eventsByFlight, SlaDefinition slaDefinition) {
        final var turns = new ArrayList<Turn>();
        for (var flight : eventsByFlight.keySet()) {
            final var flightEvents = eventsByFlight.get(flight);
            final var startTime = getEventDateTime(flightEvents, ARRIVAL);
            final var endTime = getEventDateTime(flightEvents, DEPARTURE);
            final var minutesDifference = calculateMinutesDifference(startTime, endTime);
            turns.add(new Turn(flight.flightNumber(), startTime, endTime, minutesDifference,
                    slaDefinition.getTargetTurnMinutes(), minutesDifference <= slaDefinition.getTargetTurnMinutes(), getOperations(flightEvents)));
        }
        return turns;
    }

    private int countMetSla(final List<Turn> turns) {
        return Math.toIntExact(turns.stream().filter(Turn::metSla).count());
    }

    private BigDecimal calculateAverageMinutes(final List<Turn> turns) {
        if (turns.isEmpty()) {
            return BigDecimal.ZERO;
        }
        final var totalMinutes = turns.stream()
                .map(turn -> BigDecimal.valueOf(turn.totalTurnMinutes()))
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        return totalMinutes.divide(BigDecimal.valueOf(turns.size()), 2, RoundingMode.HALF_UP);
    }

    private BigDecimal calculateSlaCompliance(final List<Turn> turns) {
        if (turns.isEmpty()) {
            return BigDecimal.ZERO;
        }
        return BigDecimal.valueOf(countMetSla(turns) * 100L)
                .divide(BigDecimal.valueOf(turns.size()), 2, RoundingMode.HALF_UP);
    }

    private LocalDateTime getEventDateTime(final List<TurnEvent> events, final String eventType) {
        return getEventDateTime(events, eventType, COMPLETED);
    }

    private LocalDateTime getEventDateTime(final List<TurnEvent> events, final String eventType, final String state) {
        return events.stream()
                .filter(e -> e.getEventType().equals(eventType) && e.getState().equals(state))
                .findFirst()
                .map(TurnEvent::getEventDateTime)
                .orElse(null);
    }

    private int calculateMinutesDifference(final LocalDateTime start, final LocalDateTime end) {
        if (start == null || end == null) {
            return 0;
        }
        return (int) Duration.between(start, end).toMinutes();
    }

    private List<Operation> getOperations(final List<TurnEvent> events) {
        return events.stream()
                .map(TurnEvent::getEventType)
                .filter(type -> !type.equals(ARRIVAL) && !type.equals(DEPARTURE))
                .distinct()
                .map(type -> {
                    final var startedAt = getEventDateTime(events, type, STARTED);
                    final var completedAt = getEventDateTime(events, type, COMPLETED);
                    return new Operation(type, startedAt, completedAt, calculateMinutesDifference(startedAt, completedAt));
                })
                .sorted(Comparator.comparing(Operation::startedAt, Comparator.nullsLast(Comparator.naturalOrder())))
                .toList();
    }

}
