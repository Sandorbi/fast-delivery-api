package com.deliverypath.exception;

public class RouteNotFoundException extends RuntimeException {
    public RouteNotFoundException(String errorMessage) {
        super(errorMessage);
    }
}
