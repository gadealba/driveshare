package com.term.driveshare.vehicle.dto;

public record VehicleSearchRecord(
    Boolean isAvailable,
    String city,
    String state,
    Float maxPrice
) {}
