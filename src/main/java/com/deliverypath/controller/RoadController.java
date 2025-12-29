package com.deliverypath.controller;

import com.deliverypath.DTO.RoadRequest;
import com.deliverypath.service.RoadService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/roads")
@RequiredArgsConstructor
public class RoadController {
    private final RoadService roadService;

    @PostMapping()
    public void addRoads(@RequestBody @Valid List<RoadRequest> requests) {
        roadService.addRoads(requests);
    }
}
