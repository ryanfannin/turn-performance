package com.interview.turn_performance.dto;

import java.time.LocalDateTime;
import java.util.List;

public record Turn(String flightNumber, LocalDateTime arrivalDateTime, LocalDateTime departureDateTime,
                   int totalTurnMinutes, int slaTargetMinutes, boolean metSla, List<Operation> operations) {

}
