package com.deliverypath.repository;

import com.deliverypath.model.City;
import com.deliverypath.model.Road;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface RoadRepository extends JpaRepository<Road, UUID> {
    Optional<Road> findByFromCityAndToCity(City fromCity, City toCity);
}
