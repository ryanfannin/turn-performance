package com.interview.turn_performance.dto;

import java.time.LocalDateTime;

public record Turn(String flightNumber, LocalDateTime arrivalDateTime, LocalDateTime departureDateTime,
                   int totalTurnMinutes, int slaTargetMinutes, boolean metSla, List<Operation> operations) {

}
