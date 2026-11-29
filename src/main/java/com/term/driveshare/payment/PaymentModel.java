package com.term.driveshare.payment;

import java.time.LocalDateTime;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import lombok.Data;

@Data @Entity 
@Table (name = "payments")
public class PaymentModel {
    @Id 
    @GeneratedValue (strategy = GenerationType.IDENTITY)
    private Long paymentId;
    
    private Long payerId;
    private Long receiverId;
    private Long vehicleId;
    private Float amount;
    private LocalDateTime paidAt;

    @PrePersist 
    public void prePresis(){
        paidAt = LocalDateTime.now();
    }

}
