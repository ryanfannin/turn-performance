package com.interview.turn_performance.dto;

import java.time.LocalDateTime;
import java.util.List;

public record PerformanceSummary(LocalDateTime from, LocalDateTime to, List<AirportPerformance> airports) {

}
