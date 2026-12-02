package com.interview.turn_performance.controller;


import com.interview.turn_performance.dto.AirportPerformance;
import com.interview.turn_performance.dto.AirportPerformanceDetail;
import com.interview.turn_performance.dto.PerformanceSummary;
import com.interview.turn_performance.dto.SlaDefinition;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/api/airports")
public class AirportsController {

    @GetMapping("/slas")
    public SlaDefinition getSlas(String request) {
        throw new UnsupportedOperationException("Not implemented yet");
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
