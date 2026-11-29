package com.term.driveshare.notification;

import java.time.LocalDateTime;

import com.term.driveshare.user.UserModel;
import com.term.driveshare.vehicle.VehicleModel;

import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GenerationType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import lombok.Data;

@Data @Entity @Table (name = "notifications")
public class NotificationModel {
    @Id @GeneratedValue (strategy = GenerationType.IDENTITY)
    private Long notificationId;

    @ManyToOne 
    @JoinColumn (name = "sender_id")
    private UserModel sender;

    @ManyToOne 
    @JoinColumn (name = "receiver_id")
    private UserModel receiver;

    @ManyToOne 
    @JoinColumn (name = "vehicle_id")
    private VehicleModel vehicle;

    private String content;

    @Enumerated (EnumType.STRING)
    private NotificationStatus status;

    private LocalDateTime sentAt;
    @PrePersist 
    public void prePersist(){
        sentAt = LocalDateTime.now();
    }
}
