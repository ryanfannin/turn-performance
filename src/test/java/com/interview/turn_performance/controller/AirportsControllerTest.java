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
    void testGetAirportPerformance() throws Exception {
        mockMvc.perform(get("/api/airports/LTN/performance?from=2026-08-01&to=2026-08-31"))
                .andExpect(status().isOk());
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


}
