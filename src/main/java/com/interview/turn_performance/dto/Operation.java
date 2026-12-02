package com.interview.turn_performance.dto;

import java.time.LocalDateTime;

public record Operation(String eventType, LocalDateTime startedAt, LocalDateTime completedAt, int durationMinutes) {

}
