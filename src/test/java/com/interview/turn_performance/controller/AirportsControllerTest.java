package com.interview.turn_performance.controller;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest(properties = "spring.datasource.url=jdbc:h2:mem:turn-performance-test;DB_CLOSE_DELAY=-1")
@AutoConfigureMockMvc
public class AirportsControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    public void testGetSlas() throws Exception {
        mockMvc.perform(get("/api/airports/slas"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(5)))
                .andExpect(jsonPath("$[*].airportCode").isNotEmpty())
                .andExpect(jsonPath("$[*].targetTurnMinutes").isNotEmpty());
    }

    @Test
    public void testGetPerformance() throws Exception {
        mockMvc.perform(get("/api/airports/performance"))
                .andExpect(status().isOk());
    }

    @Test
    public void testGetAirportPerformance() throws Exception {
        mockMvc.perform(get("/api/airports/JFK/performance"))
                .andExpect(status().isOk());
    }

}
