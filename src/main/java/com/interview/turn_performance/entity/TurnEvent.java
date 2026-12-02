package com.interview.turn_performance.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.LocalDateTime;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "turn_events")
@Getter
@NoArgsConstructor
@AllArgsConstructor
public class TurnEvent {

    @Id
    @Column(name = "event_id")
    private String eventId;

    @Column(name = "flight_number", nullable = false)
    private String flightNumber;

    @Column(name = "airport_code", nullable = false, length = 3)
    private String airportCode;

    @Column(name = "event_type", nullable = false)
    private String eventType;

    @Column(name = "state", nullable = false)
    private String state;

    // Airport-local time, no timezone
    @Column(name = "event_datetime", nullable = false)
    private LocalDateTime eventDateTime;
}
