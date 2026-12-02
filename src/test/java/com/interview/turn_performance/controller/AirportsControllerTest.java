package com.interview.turn_performance.controller;

import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EmptySource;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest(properties = "spring.datasource.url=jdbc:h2:mem:turn-performance-test;DB_CLOSE_DELAY=-1")
@AutoConfigureMockMvc
public class AirportsControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void testGetSlas() throws Exception {
        mockMvc.perform(get("/api/airports/slas"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(5)))
                .andExpect(jsonPath("$[*].airportCode").isNotEmpty())
                .andExpect(jsonPath("$[*].targetTurnMinutes").isNotEmpty());
    }

    @Test
    void testGetPerformance() throws Exception {
        mockMvc.perform(get("/api/airports/performance?from=2026-08-01&to=2026-08-31"))
                .andExpect(status().isOk());
    }

    @ParameterizedTest
    @ValueSource(strings = {"?from=2026-08-01", "?to=2026-08-31"})
    @EmptySource
    void thatMissingDatesReturnBadRequest(String params) throws Exception {
        mockMvc.perform(get("/api/airports/performance" + params))
                .andExpect(status().isBadRequest());
    }

    @Test
    void thatUnknownAirportReturnsNotFound() throws Exception {
        mockMvc.perform(get("/api/airports/LAX/performance?from=2026-08-01&to=2026-08-31"))
                .andExpect(status().isNotFound());
    }

    @ParameterizedTest
    @ValueSource(strings = {"?from=2026-08-01", "?to=2026-08-31"})
    @EmptySource
    void thatMissingDatesReturnBadRequestSingleAirport(String params) throws Exception {
        mockMvc.perform(get("/api/airports/LTN/performance" + params))
                .andExpect(status().isBadRequest());
    }

    @Test
    void thatAirportPerformanceIsCalculatedFromSeededData() throws Exception {
        mockMvc.perform(get("/api/airports/LGW/performance?from=2026-08-04&to=2026-08-05"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.airportCode").value("LGW"))
                .andExpect(jsonPath("$.from").value("2026-08-04"))
                .andExpect(jsonPath("$.to").value("2026-08-05"))
                .andExpect(jsonPath("$.turnCount").value(8))
                .andExpect(jsonPath("$.turns", hasSize(8)))
                .andExpect(jsonPath("$.turnsMeetingSla").value(7))
                .andExpect(jsonPath("$.turnsMissingSla").value(1))
                .andExpect(jsonPath("$.averageTurnMinutes").value(36.38))
                .andExpect(jsonPath("$.slaCompliancePercentage").value(87.5))
                .andExpect(jsonPath("$.dailyPerformance", hasSize(2)))
                .andExpect(jsonPath("$.turns[0].operations", hasSize(4)));
    }

    @Test
    void thatNoArrivalsInRangeReturnsEmptyPerformance() throws Exception {
        mockMvc.perform(get("/api/airports/LGW/performance?from=2025-01-01&to=2025-01-02"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.turnCount").value(0))
                .andExpect(jsonPath("$.turns", hasSize(0)))
                .andExpect(jsonPath("$.dailyPerformance", hasSize(0)));
    }

}
