package com.deliverypath.service;

import com.deliverypath.DTO.PathResponse;
import com.deliverypath.DTO.RoadPath;
import com.deliverypath.exception.RouteNotFoundException;
import com.deliverypath.model.City;
import com.deliverypath.model.Road;
import com.deliverypath.repository.RoadRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Arrays;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class PathServiceTest {

    @Mock
    private RoadRepository roadRepository;

    @InjectMocks
    private PathService pathService;

    private City jakarta;
    private City bandung;
    private City surabaya;

    @BeforeEach
    void setUp() {
        jakarta = createCity("jakarta");
        bandung = createCity("bandung");
        surabaya = createCity("surabaya");
    }

    private City createCity(String name) {
        City city = new City();
        city.setId(UUID.randomUUID());
        city.setName(name);
        return city;
    }

    private Road createRoad(City from, City to, int travelTime) {
        Road road = new Road();
        road.setFromCity(from);
        road.setToCity(to);
        road.setTravelTimeMinutes(travelTime);
        return road;
    }

    @Test
    void findFastestPath_MultiplePaths_ChoosesFastest() {
        List<Road> roads = Arrays.asList(
            createRoad(jakarta, bandung, 180),
            createRoad(bandung, surabaya, 200),
            createRoad(jakarta, surabaya, 700)
        );
        when(roadRepository.findAll()).thenReturn(roads);

        PathResponse response = pathService.findFastestPath("Jakarta", "Surabaya");

        assertEquals(380, response.getTotalTravelTimeMinutes());
        assertEquals(3, response.getPathCities().size());
        assertTrue(response.getPathCities().contains("bandung"));
    }

    @Test
    void findFastestPath_NoPathExists_ThrowsException() {
        List<Road> roads = List.of(
                createRoad(jakarta, bandung, 180)
        );
        when(roadRepository.findAll()).thenReturn(roads);

        RouteNotFoundException exception = assertThrows(
            RouteNotFoundException.class,
            () -> pathService.findFastestPath("Jakarta", "New York")
        );
        assertTrue(exception.getMessage().contains("No route found"));
    }

    @Test
    void findFastestPath_MultipleRoadsBetweenSameCities_ChoosesFastest() {
        List<Road> roads = Arrays.asList(
            createRoad(jakarta, bandung, 180),
            createRoad(jakarta, bandung, 250),
            createRoad(bandung, surabaya, 200)
        );
        when(roadRepository.findAll()).thenReturn(roads);

        PathResponse response = pathService.findFastestPath("Jakarta", "Surabaya");

        assertEquals(380, response.getTotalTravelTimeMinutes());
        RoadPath firstRoad = response.getPathRoads().get(0);
        assertEquals(180, firstRoad.getTravelTimeMinutes());
    }

}

