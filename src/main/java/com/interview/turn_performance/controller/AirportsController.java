package com.interview.turn_performance.controller;


import com.interview.turn_performance.dto.AirportPerformanceDetail;
import com.interview.turn_performance.dto.PerformanceSummary;
import com.interview.turn_performance.dto.SlaDefinition;
import com.interview.turn_performance.service.PerformanceService;
import com.interview.turn_performance.service.SlaService;
import java.time.LocalDate;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/airports")
@RequiredArgsConstructor
public class AirportsController {

    private final SlaService slaService;
    private final PerformanceService performanceService;

    @GetMapping("/slas")
    public List<SlaDefinition> getSlas() {
        return slaService.getSlas();
    }

    @GetMapping("/performance")
    public PerformanceSummary getPerformance(
            @RequestParam(required = true) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam(required = true) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to) {
        throw new UnsupportedOperationException("Not implemented yet");
    }

    @GetMapping("{airportCode}/performance")
    public AirportPerformanceDetail getAirportPerformance(
            @PathVariable String airportCode,
            @RequestParam(required = true) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam(required = true) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to) {
        return performanceService.getPerformanceForAirport(airportCode, from, to);
    }
}
