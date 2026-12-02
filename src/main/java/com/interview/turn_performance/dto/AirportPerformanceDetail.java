package com.interview.turn_performance.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public record AirportPerformanceDetail(String airportCode, LocalDateTime from, LocalDateTime to,
                                       int turnCount, BigDecimal averageTurnMinutes, int turnsMeetingSla, int turnsMissingSla,
                                       BigDecimal slaCompliancePercentage, List<DailyPerformance> dailyPerformance, List<Turn> turns) {

}
