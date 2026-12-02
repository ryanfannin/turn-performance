package com.interview.turn_performance.controller;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(AirportsController.class)
public class AirportsControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    public void testGetSlas() throws Exception {
        mockMvc.perform(get("/api/airports/slas"))
                .andExpect(status().isOk());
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
