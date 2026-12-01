package com.term.driveshare.booking;

import java.time.LocalDateTime;

import com.term.driveshare.user.UserModel;
import com.term.driveshare.vehicle.VehicleModel;

import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import lombok.Data;

 
@Data 
@Entity 
@Table (name = "bookings")
public class BookingModel {

    @Id 
    @GeneratedValue (strategy = GenerationType.IDENTITY)
    private Long bookingId;

    @ManyToOne 
    @JoinColumn (name = "user_id")
    private UserModel user;

    @OneToOne 
    @JoinColumn(name = "vehicle_id", unique = true)
    private VehicleModel vehicle;

    @Enumerated(EnumType.STRING)
    private  BookingStatus status = BookingStatus.PENDING;
    
    private LocalDateTime startTime;
    private LocalDateTime endTime;
    private LocalDateTime bookedAt;

    @PrePersist 
    public void prePersist() {
        bookedAt = LocalDateTime.now();
    }
}
