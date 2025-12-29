package com.deliverypath.DTO;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class RoadRequest {
    @NotBlank
    private String fromCity;

    @NotBlank
    private String toCity;

    @Min(0)
    private int travelTimeMinutes;
}
