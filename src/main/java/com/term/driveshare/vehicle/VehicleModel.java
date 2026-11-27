package com.term.driveshare.vehicle;

import java.time.LocalDate;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Data;

@Data @Entity 
@Table (
    name = "vehicle"
)
public class VehicleModel {
@Id @GeneratedValue (strategy = GenerationType.IDENTITY)
    private Long vehicleId;
    private String model;
    private String make;
    private short year;
    private int mileage;
    private boolean isAvailable;
    private String addressLine1,addressLine2;
    private String city,state,country;
    private short zipcode;
    private float price;
}