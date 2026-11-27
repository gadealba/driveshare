package com.term.driveshare.vehicle;


import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotBlank;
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
     @NotBlank(message = "year cannot be empty.")
    private short year;
     @NotBlank(message = "miles cannot be empty.")
    private int mileage;
     @NotBlank(message = "availability cannot be empty.")
    private boolean isAvailable;
     @NotBlank(message = "address details cannot be empty.")
    private String addressLine1,city,state,country;
    @NotBlank(message ="zipcode cannot be empty." )
    private short zipcode;

    private String addressLine2;
    @NotBlank(message = "price cannot be empty.")
    private float price;
}