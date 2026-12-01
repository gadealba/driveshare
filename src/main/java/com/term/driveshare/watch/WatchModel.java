package com.term.driveshare.watch;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Data;

@Data 
@Entity 
@Table (name = "watch_list")
public class WatchModel {

     @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long watchId;

    private Long userId; // renter.

    private Long vehicleId;

    private Boolean watchAvailability;

    private Float targetPrice;
}
