package com.term.driveshare.vehicle;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data @Entity 
@Table (
    name = "vehicle"
)
public class VehicleModel {
    @Id @GeneratedValue (strategy = GenerationType.IDENTITY)
    private Long vehicleId;
    @NotBlank(message = "model name cannot be empty.")
    private String model;
     @NotBlank(message = "car manufacture cannot be empty.")
    private String make;
     @NotNull(message = "year cannot be empty.")
     @Positive(message = "year cannot be less than or equal to 0.")
    private Short year;
     @NotNull(message = "miles cannot be empty.")
     @Positive (message = "miles cannot be less than or equal to 0")
    private Integer mileage;
     @NotNull(message = "availability cannot be null.")
    private Boolean isAvailable;
     @NotBlank(message = "address details cannot be empty.")
    private String addressLine1,city,state,country;
    @NotNull(message = "zipcode cannot be empty.")
    @Positive(message ="zipcode cannot be empty." )
    private Integer zipcode;

    private String addressLine2;
    @NotNull(message = "price cannot be empty.")
    @Positive (message = "price cannot be less than or equal to 0.")
    private Float price;
    
    @NotNull (message = "owner Id cannot be empty")
    @Positive(message = "owner id cannot be less than 0")
    private Long ownerId;
}