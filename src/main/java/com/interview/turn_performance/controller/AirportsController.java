package com.interview.turn_performance.controller;


import com.interview.turn_performance.dto.AirportPerformanceDetail;
import com.interview.turn_performance.dto.PerformanceSummary;
import com.interview.turn_performance.dto.SlaDefinition;
import com.interview.turn_performance.service.PerformanceService;
import com.interview.turn_performance.service.SlaService;
import java.time.LocalDate;
import java.util.List;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/airports")
@RequiredArgsConstructor
@Slf4j
public class AirportsController {

    private final SlaService slaService;
    private final PerformanceService performanceService;

    @GetMapping("/slas")
    public List<SlaDefinition> getSlas() {
        log.info("Getting SLAs");
        return slaService.getSlas();
    }

    @GetMapping("/performance")
    public PerformanceSummary getPerformance(
            @RequestParam(required = true) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam(required = true) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to) {
        log.info("Getting performance from {} to {}", from, to);
        return performanceService.getPerformance(from, to);
    }

    @GetMapping("{airportCode}/performance")
    public AirportPerformanceDetail getAirportPerformance(
            @PathVariable String airportCode,
            @RequestParam(required = true) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam(required = true) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to) {
        log.info("Getting performance for airport {} from {} to {}", airportCode, from, to);
        return performanceService.getPerformanceForAirport(airportCode, from, to);
    }
}
