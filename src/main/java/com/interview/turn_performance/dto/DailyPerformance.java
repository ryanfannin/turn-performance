package com.interview.turn_performance.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

public record DailyPerformance(LocalDate date, int turnCount,
                               BigDecimal averageTurnMinutes, BigDecimal slaCompliancePercentage) {

}
