package com.interview.turn_performance.controller;


import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/api/airports")
public class AirportsController {

    @GetMapping("/slas")
    public String getSlas(String request) {
        throw new UnsupportedOperationException("Not implemented yet");
    }

    @GetMapping("/performance")
    public String getPerformance(String request) {
        throw new UnsupportedOperationException("Not implemented yet");
    }

    @GetMapping("{airportCode}/performance")
    public String getAirportPerformance(String airportCode) {
        throw new UnsupportedOperationException("Not implemented yet");
    }
}
