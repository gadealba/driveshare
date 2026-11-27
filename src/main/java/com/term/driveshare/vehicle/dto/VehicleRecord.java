package com.term.driveshare.vehicle.dto;

public record VehicleRecord(
    String model,
    String make,
    short year,
    int mileage,
    boolean isAvailable,
    String addressLine1,
    String city,
    String state,
    String country,
    short zipcode,
    String addressLine2,
    float price
) {}
