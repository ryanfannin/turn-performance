package com.interview.turn_performance.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.tuple;
import static org.assertj.core.api.AssertionsForClassTypes.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.when;

import com.interview.turn_performance.dto.Operation;
import com.interview.turn_performance.entity.SlaDefinition;
import com.interview.turn_performance.entity.TurnEvent;
import com.interview.turn_performance.exception.UnknownAirportException;
import com.interview.turn_performance.repository.SlaDefinitionRepository;
import com.interview.turn_performance.repository.TurnEventRepository;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
public class PerformanceServiceTest {

    private static final String AIRPORT = "LGW";
    private static final LocalDate FROM = LocalDate.of(2026, 8, 3);
    private static final LocalDate TO = LocalDate.of(2026, 8, 5);

    @Mock
    private TurnEventRepository turnEventRepository;

    @Mock
    private SlaDefinitionRepository slaDefinitionRepository;

    @InjectMocks
    private PerformanceService service;

    @Test
    void thatUnknownAirportExceptionIsThrownWhenAirportCodeIsNotFound() {
        final var airportCode = "XYZ";

        when(turnEventRepository.findAllByAirportCodeAndEventTypeAndEventDateTimeBetweenOrderByEventDateTime(eq(airportCode), eq("aircraftArrival"), any(), any())).thenReturn(List.of());
        when(slaDefinitionRepository.findByAirportCode(airportCode)).thenReturn(null);

        assertThatThrownBy(() -> service.getPerformanceForAirport(airportCode, LocalDate.now().minusDays(1), LocalDate.now()))
                .isInstanceOf(UnknownAirportException.class)
                .hasMessage("Unknown airport code: " + airportCode);
    }

    @Test
    void thatUnknownAirportExceptionIsThrownWhenAirportHasNoSla() {
        when(slaDefinitionRepository.findByAirportCode(AIRPORT)).thenReturn(null);
        givenTurn("EZY1", at(3, 6, 0), 31);

        assertThatThrownBy(() -> service.getPerformanceForAirport(AIRPORT, FROM, TO))
                .isInstanceOf(UnknownAirportException.class);
    }

    @Test
    void thatEmptyPerformanceIsReturnedWhenNoArrivalsInRange() {
        givenSla(40);
        when(turnEventRepository.findAllByAirportCodeAndEventTypeAndEventDateTimeBetweenOrderByEventDateTime(
                eq(AIRPORT), eq("aircraftArrival"), any(), any())).thenReturn(List.of());

        final var result = service.getPerformanceForAirport(AIRPORT, FROM, TO);

        assertThat(result.turnCount()).isZero();
        assertThat(result.turns()).isEmpty();
        assertThat(result.dailyPerformance()).isEmpty();
        assertThat(result.averageTurnMinutes()).isEqualByComparingTo("0");
        assertThat(result.slaCompliancePercentage()).isEqualByComparingTo("0");
    }

    @Test
    void thatTurnTimesAndOperationsAreCalculatedFromEvents() {
        givenSla(40);
        givenTurn("EZY1", at(3, 6, 0), 31);

        final var result = service.getPerformanceForAirport(AIRPORT, FROM, TO);

        assertThat(result.turns()).hasSize(1);
        final var turn = result.turns().getFirst();
        assertThat(turn.flightNumber()).isEqualTo("EZY1");
        assertThat(turn.arrivalDateTime()).isEqualTo(at(3, 6, 0));
        assertThat(turn.departureDateTime()).isEqualTo(at(3, 6, 31));
        assertThat(turn.totalTurnMinutes()).isEqualTo(31);
        assertThat(turn.slaTargetMinutes()).isEqualTo(40);
        assertThat(turn.metSla()).isTrue();
        assertThat(turn.operations()).extracting(Operation::eventType, Operation::durationMinutes)
                .containsExactly(
                        tuple("aircraftUnloading", 6),
                        tuple("aircraftCleaning", 4),
                        tuple("aircraftLoading", 10),
                        tuple("departurePreparation", 4));
    }

    @Test
    void thatEventOrderDoesNotAffectOperationDurations() {
        givenSla(40);
        givenTurn("EZY1", at(3, 6, 0), 31, true);

        final var turn = service.getPerformanceForAirport(AIRPORT, FROM, TO).turns().getFirst();

        assertThat(turn.operations()).extracting(Operation::durationMinutes).containsExactly(6, 4, 10, 4);
    }

    @Test
    void thatSlaIsMetWhenTotalEqualsTargetAndMissedWhenOver() {
        givenSla(40);
        givenTurn("EZY1", at(3, 6, 0), 40);
        givenTurn("EZY2", at(3, 7, 0), 41);

        final var turns = service.getPerformanceForAirport(AIRPORT, FROM, TO).turns();

        assertThat(turns).extracting(t -> t.metSla()).containsExactly(true, false);
    }

    @Test
    void thatAggregatesAreCalculatedAcrossTurns() {
        givenSla(40);
        givenTurn("EZY1", at(3, 6, 0), 30);
        givenTurn("EZY2", at(3, 7, 0), 35);
        givenTurn("EZY3", at(3, 8, 0), 50);

        final var result = service.getPerformanceForAirport(AIRPORT, FROM, TO);

        assertThat(result.airportCode()).isEqualTo(AIRPORT);
        assertThat(result.from()).isEqualTo(FROM);
        assertThat(result.to()).isEqualTo(TO);
        assertThat(result.turnCount()).isEqualTo(3);
        assertThat(result.averageTurnMinutes()).isEqualByComparingTo("38.33");
        assertThat(result.turnsMeetingSla()).isEqualTo(2);
        assertThat(result.turnsMissingSla()).isEqualTo(1);
        assertThat(result.slaCompliancePercentage()).isEqualByComparingTo("66.67");
    }

    @Test
    void thatReusedFlightNumbersProduceSeparateTurnsAndDailyPerformance() {
        givenSla(40);
        givenTurn("EZY1", at(4, 6, 0), 30);
        givenTurn("EZY1", at(3, 6, 0), 50);
        givenTurn("EZY2", at(3, 9, 0), 36);

        final var result = service.getPerformanceForAirport(AIRPORT, FROM, TO);

        assertThat(result.turns()).hasSize(3);
        assertThat(result.dailyPerformance()).hasSize(2);

        final var day3 = result.dailyPerformance().get(0);
        assertThat(day3.date()).isEqualTo(at(3, 0, 0).toLocalDate());
        assertThat(day3.turnCount()).isEqualTo(2);
        assertThat(day3.averageTurnMinutes()).isEqualByComparingTo("43.00");
        assertThat(day3.slaCompliancePercentage()).isEqualByComparingTo("50.00");

        final var day4 = result.dailyPerformance().get(1);
        assertThat(day4.date()).isEqualTo(at(4, 0, 0).toLocalDate());
        assertThat(day4.turnCount()).isEqualTo(1);
        assertThat(day4.averageTurnMinutes()).isEqualByComparingTo("30.00");
        assertThat(day4.slaCompliancePercentage()).isEqualByComparingTo(BigDecimal.valueOf(100));
    }

    @Test
    void thatSummaryContainsEveryAirportWithItsOwnFigures() {
        givenSla(40);
        for (final var other : List.of("LTN", "MAN", "BRS", "AMS")) {
            when(slaDefinitionRepository.findByAirportCode(other)).thenReturn(new SlaDefinition(other, 40));
        }
        givenTurn("EZY1", at(3, 6, 0), 30);
        givenTurn("EZY2", at(3, 7, 0), 50);
        when(turnEventRepository.findAllByAirportCodeAndEventTypeAndEventDateTimeBetweenOrderByEventDateTime(
                eq("LTN"), eq("aircraftArrival"), any(), any())).thenReturn(List.of());

        final var summary = service.getPerformance(FROM, TO);

        assertThat(summary.from()).isEqualTo(FROM);
        assertThat(summary.to()).isEqualTo(TO);
        assertThat(summary.airports()).extracting(a -> a.airportCode())
                .containsExactly("LGW", "LTN", "MAN", "BRS", "AMS");

        final var lgw = summary.airports().getFirst();
        assertThat(lgw.turnCount()).isEqualTo(2);
        assertThat(lgw.averageTurnMinutes()).isEqualByComparingTo("40.00");
        assertThat(lgw.turnsMeetingSla()).isEqualTo(1);
        assertThat(lgw.turnsMissingSla()).isEqualTo(1);
        assertThat(lgw.slaCompliancePercentage()).isEqualByComparingTo("50.00");
        assertThat(lgw.dailyPerformance()).hasSize(1);
    }

    @Test
    void thatSummaryReturnsZeroedAirportsWhenThereIsNoData() {
        for (final var code : List.of("LGW", "LTN", "MAN", "BRS", "AMS")) {
            when(slaDefinitionRepository.findByAirportCode(code)).thenReturn(new SlaDefinition(code, 40));
        }

        final var summary = service.getPerformance(FROM, TO);

        assertThat(summary.airports()).hasSize(5).allSatisfy(airport -> {
            assertThat(airport.turnCount()).isZero();
            assertThat(airport.dailyPerformance()).isEmpty();
            assertThat(airport.slaCompliancePercentage()).isEqualByComparingTo("0");
        });
    }

    private void givenSla(final int targetMinutes) {
        when(slaDefinitionRepository.findByAirportCode(AIRPORT)).thenReturn(new SlaDefinition(AIRPORT, targetMinutes));
    }

    private final List<TurnEvent> arrivals = new ArrayList<>();

    private void givenTurn(final String flight, final LocalDateTime arrival, final int totalMinutes) {
        givenTurn(flight, arrival, totalMinutes, false);
    }

    // Stubs the arrival query with every turn registered so far, and the events query for this turn
    private void givenTurn(final String flight, final LocalDateTime arrival, final int totalMinutes,
                           final boolean shuffled) {
        final var events = new ArrayList<>(List.of(
                event(flight, "aircraftArrival", "COMPLETED", arrival),
                event(flight, "aircraftUnloading", "STARTED", arrival.plusMinutes(2)),
                event(flight, "aircraftUnloading", "COMPLETED", arrival.plusMinutes(8)),
                event(flight, "aircraftCleaning", "STARTED", arrival.plusMinutes(9)),
                event(flight, "aircraftCleaning", "COMPLETED", arrival.plusMinutes(13)),
                event(flight, "aircraftLoading", "STARTED", arrival.plusMinutes(14)),
                event(flight, "aircraftLoading", "COMPLETED", arrival.plusMinutes(24)),
                event(flight, "departurePreparation", "STARTED", arrival.plusMinutes(25)),
                event(flight, "departurePreparation", "COMPLETED", arrival.plusMinutes(29)),
                event(flight, "aircraftDeparture", "COMPLETED", arrival.plusMinutes(totalMinutes))));
        if (shuffled) {
            Collections.reverse(events);
        }

        arrivals.add(events.stream().filter(e -> e.getEventType().equals("aircraftArrival")).findFirst().orElseThrow());
        lenient().when(turnEventRepository.findAllByAirportCodeAndEventTypeAndEventDateTimeBetweenOrderByEventDateTime(
                eq(AIRPORT), eq("aircraftArrival"), any(), any())).thenReturn(List.copyOf(arrivals));
        lenient().when(turnEventRepository.findFirst10ByAirportCodeAndFlightNumberAndEventDateTimeGreaterThanEqualOrderByEventDateTime(
                AIRPORT, flight, arrival)).thenReturn(events);
    }

    private static TurnEvent event(final String flight, final String type, final String state,
                                   final LocalDateTime time) {
        return new TurnEvent(flight + "-" + type + "-" + state + "-" + time, flight, AIRPORT, type, state, time);
    }

    private static LocalDateTime at(final int day, final int hour, final int minute) {
        return LocalDateTime.of(2026, 8, day, hour, minute);
    }

}
