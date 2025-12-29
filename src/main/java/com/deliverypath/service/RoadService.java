package com.deliverypath.service;

import com.deliverypath.DTO.RoadRequest;
import com.deliverypath.model.City;
import com.deliverypath.model.Road;
import com.deliverypath.repository.CityRepository;
import com.deliverypath.repository.RoadRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class RoadService {
    private final RoadRepository roadRepository;
    private final CityRepository cityRepository;

    private City findOrCreateCity(String city) {
        String normalizedCity = city.trim().toLowerCase();
        Optional<City> cityToFind = cityRepository.findByNameIgnoreCase(normalizedCity);
        if(cityToFind.isEmpty()) {
            City newCity = new City();
            newCity.setName(normalizedCity);
            return cityRepository.save(newCity);
        }
        return cityToFind.get();
    }

    @Transactional
    public void addRoads(List<RoadRequest> requests) {
        for(RoadRequest road : requests) {
            City from = findOrCreateCity(road.getFromCity());
            City to = findOrCreateCity(road.getToCity());

            Optional<Road> existingRoad = roadRepository.findByFromCityAndToCity(from, to);
            if (existingRoad.isPresent()) {
                Road roadToUpdate = existingRoad.get();
                roadToUpdate.setTravelTimeMinutes(road.getTravelTimeMinutes());
                roadRepository.save(roadToUpdate);
            } else {
                Road newRoad = new Road();
                newRoad.setFromCity(from);
                newRoad.setToCity(to);
                newRoad.setTravelTimeMinutes(road.getTravelTimeMinutes());
                roadRepository.save(newRoad);
            }
        }
    }

}
