package com.interview.turn_performance.controller;


import com.interview.turn_performance.dto.AirportPerformance;
import com.interview.turn_performance.dto.AirportPerformanceDetail;
import com.interview.turn_performance.dto.PerformanceSummary;
import com.interview.turn_performance.dto.SlaDefinition;
import com.interview.turn_performance.service.SlaService;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/airports")
@RequiredArgsConstructor
public class AirportsController {

    private final SlaService slaService;

    @GetMapping("/slas")
    public List<SlaDefinition> getSlas() {
        return slaService.getSlas();
    }

    @GetMapping("/performance")
    public PerformanceSummary getPerformance(String request) {
        throw new UnsupportedOperationException("Not implemented yet");
    }

    @GetMapping("{airportCode}/performance")
    public AirportPerformanceDetail getAirportPerformance(String airportCode) {
        throw new UnsupportedOperationException("Not implemented yet");
    }
}
