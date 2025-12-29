package com.deliverypath.DTO;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.List;

@Getter
@AllArgsConstructor
public class PathResponse {
    private final List<String> pathCities;
    private final List<RoadPath> pathRoads;
    private final int totalTravelTimeMinutes;
}
