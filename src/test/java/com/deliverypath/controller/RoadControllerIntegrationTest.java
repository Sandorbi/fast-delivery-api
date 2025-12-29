package com.deliverypath.controller;

import com.deliverypath.DTO.RoadRequest;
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

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class RoadControllerIntegrationTest {

    @Autowired private MockMvc mockMvc;
    @Autowired private ObjectMapper objectMapper;
    @Autowired private CityRepository cityRepository;
    @Autowired private RoadRepository roadRepository;

    @BeforeEach
    void setUp() {
        roadRepository.deleteAll();
        cityRepository.deleteAll();
    }


    private void performRoadPost(List<RoadRequest> requests, int expectedStatus) throws Exception {
        mockMvc.perform(post("/roads")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(requests)))
                .andExpect(status().is(expectedStatus));
    }

    private City quickCity(String name) {
        City city = new City();
        city.setName(name.toLowerCase());
        return cityRepository.save(city);
    }


    @Test
    void addRoads_NewCities_CreatesAllEntities() throws Exception {
        RoadRequest req = new RoadRequest();
        req.setFromCity("Jakarta");
        req.setToCity("Bandung");
        req.setTravelTimeMinutes(180);

        performRoadPost(List.of(req), 200);

        assertTrue(cityRepository.findByNameIgnoreCase("jakarta").isPresent());
        assertEquals(1, roadRepository.count());
    }

    @Test
    void addRoads_ExistingRoad_UpdatesTravelTime() throws Exception {
        City jkt = quickCity("jakarta");
        City bdg = quickCity("bandung");
        Road oldRoad = new Road();
        oldRoad.setFromCity(jkt);
        oldRoad.setToCity(bdg);
        oldRoad.setTravelTimeMinutes(150);
        roadRepository.save(oldRoad);

        RoadRequest updateReq = new RoadRequest();
        updateReq.setFromCity("jakarta");
        updateReq.setToCity("bandung");
        updateReq.setTravelTimeMinutes(200);
        performRoadPost(List.of(updateReq), 200);

        Road updated = roadRepository.findByFromCityAndToCity(jkt, bdg).orElseThrow();
        assertEquals(200, updated.getTravelTimeMinutes());
        assertEquals(1, roadRepository.count());
    }

    @Test
    void addRoads_CaseInsensitivity_Works() throws Exception {
        RoadRequest req = new RoadRequest();
        req.setFromCity("JaKaRtA");
        req.setToCity("bAnDuNg");
        req.setTravelTimeMinutes(100);

        performRoadPost(List.of(req), 200);

        assertTrue(cityRepository.findByNameIgnoreCase("jakarta").isPresent());
    }

    @Test
    void addRoads_InvalidData_ReturnsBadRequest() throws Exception {
        RoadRequest req1 = new RoadRequest();
        req1.setFromCity("");
        req1.setToCity("Bandung");
        req1.setTravelTimeMinutes(100);
        performRoadPost(List.of(req1), 400);

        RoadRequest req2 = new RoadRequest();
        req2.setFromCity("Jakarta");
        req2.setToCity("Bandung");
        req2.setTravelTimeMinutes(-10);
        performRoadPost(List.of(req2), 400);
    }
}