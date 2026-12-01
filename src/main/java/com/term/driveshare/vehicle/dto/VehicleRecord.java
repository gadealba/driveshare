package com.term.driveshare.vehicle.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record VehicleRecord(
    @NotBlank(message = "model name cannot be empty.")
     String model,
     @NotBlank(message = "car manufacture cannot be empty.")
     String make,
     @NotNull(message = "year cannot be empty.")
     @Positive(message = "year cannot be less than or equal to 0.")
     Short year,
     @NotNull(message = "miles cannot be empty.")
     @Positive (message = "miles cannot be less than or equal to 0")
     Integer mileage,
     @NotNull(message = "availability cannot be null.")
     Boolean isAvailable,
     @NotBlank(message = "address details cannot be empty.")
     String addressLine1,
     @NotBlank(message = "address line cannot be empty.")
     String city,
     @NotBlank(message = "state cannot be empty.")
     String state,
     @NotBlank(message = "country cannot be empty.")
     String country,
     @NotNull(message = "zipcode cannot be empty.")
     @Positive(message ="zipcode cannot be empty." )
     Integer zipcode,
     String addressLine2,
     @NotNull(message = "price cannot be empty.")
     @Positive (message = "price cannot be less than or equal to 0.")
     Float price,
     @NotNull (message = "owner id cannot be empty.")
     Long ownerId
     
) {}
