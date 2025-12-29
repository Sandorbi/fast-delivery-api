package com.deliverypath.service;

import com.deliverypath.DTO.RoadRequest;
import com.deliverypath.model.City;
import com.deliverypath.model.Road;
import com.deliverypath.repository.CityRepository;
import com.deliverypath.repository.RoadRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class RoadServiceTest {

    @Mock private RoadRepository roadRepository;
    @Mock private CityRepository cityRepository;
    @InjectMocks private RoadService roadService;

    private City jakarta;
    private City bandung;

    @BeforeEach
    void setUp() {
        jakarta = new City(); jakarta.setName("jakarta"); jakarta.setId(UUID.randomUUID());
        bandung = new City(); bandung.setName("bandung"); bandung.setId(UUID.randomUUID());
    }

    @Test
    void addRoads_NewCities_CreatesBothCitiesAndRoad() {
        RoadRequest request = new RoadRequest();
        request.setFromCity("Jakarta");
        request.setToCity("Bandung");
        request.setTravelTimeMinutes(180);

        when(cityRepository.findByNameIgnoreCase(anyString())).thenReturn(Optional.empty());
        when(cityRepository.save(any(City.class))).thenAnswer(i -> i.getArgument(0));
        when(roadRepository.findByFromCityAndToCity(any(City.class), any(City.class))).thenReturn(Optional.empty());

        roadService.addRoads(List.of(request));

        verify(cityRepository, times(2)).save(any(City.class));
        verify(roadRepository).save(any(Road.class));
    }

    @Test
    void addRoads_ExistingRoad_UpdatesTravelTime() {
        RoadRequest request = new RoadRequest();
        request.setFromCity("Jakarta");
        request.setToCity("Bandung");
        request.setTravelTimeMinutes(200);

        Road existingRoad = new Road();
        existingRoad.setFromCity(jakarta);
        existingRoad.setToCity(bandung);
        existingRoad.setTravelTimeMinutes(180);

        when(cityRepository.findByNameIgnoreCase("jakarta")).thenReturn(Optional.of(jakarta));
        when(cityRepository.findByNameIgnoreCase("bandung")).thenReturn(Optional.of(bandung));
        when(roadRepository.findByFromCityAndToCity(jakarta, bandung))
                .thenReturn(Optional.of(existingRoad));

        roadService.addRoads(List.of(request));

        ArgumentCaptor<Road> roadCaptor = ArgumentCaptor.forClass(Road.class);
        verify(roadRepository).save(roadCaptor.capture());
        assertEquals(200, roadCaptor.getValue().getTravelTimeMinutes());
    }
}



