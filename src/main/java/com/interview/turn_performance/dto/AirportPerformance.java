package com.interview.turn_performance.dto;

import java.math.BigDecimal;
import java.util.List;

public record AirportPerformance(String airportCode, int turnCount,
                                 BigDecimal averageTurnMinutes, int turnsMeetingSla,
                                 int turnsMissingSla, BigDecimal slaCompliancePercentage,
                                 List<DailyPerformance> dailyPerformance) {

}
