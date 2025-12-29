package com.deliverypath.controller;

import com.deliverypath.DTO.PathResponse;
import com.deliverypath.DTO.RouteRequest;
import com.deliverypath.service.PathService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/routes")
@RequiredArgsConstructor
public class RouteController {
    private final PathService pathService;

    @PostMapping("/fastest")
    public PathResponse findFastestRoute(@RequestBody RouteRequest request) {
        return pathService.findFastestPath(request.getSourceCity(), request.getDestinationCity());
    }
}
