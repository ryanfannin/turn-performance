package com.interview.turn_performance.repository;

import com.interview.turn_performance.entity.TurnEvent;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TurnEventRepository extends JpaRepository<TurnEvent, String> {

    List<TurnEvent> findAllByAirportCodeAndEventTypeAndEventDateTimeBetweenOrderByEventDateTime(String airportCode, String eventType, LocalDateTime start, LocalDateTime end);

    List<TurnEvent> findFirst10ByAirportCodeAndFlightNumberAndEventDateTimeGreaterThanEqualOrderByEventDateTime(String airportCode, String flightNumber, LocalDateTime from);

}
