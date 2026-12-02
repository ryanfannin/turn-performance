package com.interview.turn_performance.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public record AirportPerformanceDetail(String airportCode, LocalDate from, LocalDate to,
                                       int turnCount, BigDecimal averageTurnMinutes, int turnsMeetingSla, int turnsMissingSla,
                                       BigDecimal slaCompliancePercentage, List<DailyPerformance> dailyPerformance, List<Turn> turns) {

}
