package com.deliverypath.controller;

import com.deliverypath.DTO.PathResponse;
import com.deliverypath.DTO.RouteRequest;
import com.deliverypath.model.City;
import com.deliverypath.model.Road;
import com.deliverypath.repository.CityRepository;
import com.deliverypath.repository.RoadRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class RouteControllerIntegrationTest {

    @Autowired private MockMvc mockMvc;
    @Autowired private ObjectMapper objectMapper;
    @Autowired private CityRepository cityRepository;
    @Autowired private RoadRepository roadRepository;

    private City jakarta, bandung, surabaya;

    @BeforeEach
    void setUp() {
        roadRepository.deleteAll();
        cityRepository.deleteAll();
        jakarta = saveCity("jakarta");
        bandung = saveCity("bandung");
        surabaya = saveCity("surabaya");
    }

    private City saveCity(String name) {
        City city = new City();
        city.setName(name);
        return cityRepository.save(city);
    }

    private void saveRoad(City from, City to, int time) {
        Road road = new Road();
        road.setFromCity(from);
        road.setToCity(to);
        road.setTravelTimeMinutes(time);
        roadRepository.save(road);
    }

    private PathResponse getFastestPath(String from, String to) throws Exception {
        RouteRequest request = new RouteRequest();
        request.setSourceCity(from);
        request.setDestinationCity(to);

        String json = mockMvc.perform(post("/routes/fastest")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();

        return objectMapper.readValue(json, PathResponse.class);
    }


    @Test
    void findFastestRoute_ChoosesDijkstraOptimal() throws Exception {
        saveRoad(jakarta, bandung, 180);
        saveRoad(bandung, surabaya, 200);
        saveRoad(jakarta, surabaya, 500);

        PathResponse response = getFastestPath("Jakarta", "Surabaya");

        assertEquals(380, response.getTotalTravelTimeMinutes());
        assertTrue(response.getPathCities().contains("bandung"));
    }

    @Test
    void findFastestRoute_NoPathExists_Returns404() throws Exception {
        saveRoad(jakarta, bandung, 180);
        saveCity("isolated");

        RouteRequest request = new RouteRequest();
        request.setSourceCity("Jakarta");
        request.setDestinationCity("isolated");

        mockMvc.perform(post("/routes/fastest")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isNotFound());
    }

    @Test
    void findFastestRoute_CaseInsensitive_Works() throws Exception {
        saveRoad(jakarta, bandung, 180);
        PathResponse response = getFastestPath("jAkArTa", "BANDUNG");
        assertEquals(180, response.getTotalTravelTimeMinutes());
    }

    @Test
    void findFastestRoute_CycleInMap_DoesNotLoop() throws Exception {
        City cityA = saveCity("a");
        City cityB = saveCity("b");
        City cityC = saveCity("c");

        saveRoad(cityA, cityB, 10);
        saveRoad(cityB, cityC, 10);
        saveRoad(cityC, cityA, 10); 
        saveRoad(cityB, surabaya, 50);

        PathResponse response = getFastestPath("a", "surabaya");
        assertEquals(60, response.getTotalTravelTimeMinutes());
    }

    @Test
    void findFastestRoute_SameSourceAndDestination_ReturnsZero() throws Exception {
        saveRoad(jakarta, bandung, 180);
        PathResponse response = getFastestPath("Jakarta", "Jakarta");
        assertEquals(0, response.getTotalTravelTimeMinutes());
        assertEquals(1, response.getPathCities().size());
    }
}