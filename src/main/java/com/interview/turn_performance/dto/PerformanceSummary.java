package com.interview.turn_performance.dto;

import java.time.LocalDate;
import java.util.List;

public record PerformanceSummary(LocalDate from, LocalDate to, List<AirportPerformance> airports) {

}
