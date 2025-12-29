package com.deliverypath.DTO;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class RoadPath {
    private final String fromCity;
    private final String toCity;
    private final int travelTimeMinutes;
}
