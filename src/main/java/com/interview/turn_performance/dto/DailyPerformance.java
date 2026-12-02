package com.interview.turn_performance.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record DailyPerformance(LocalDateTime date, int turnCount,
                               BigDecimal averageTurnMinutes, BigDecimal slaCompliancePercentage) {

}
