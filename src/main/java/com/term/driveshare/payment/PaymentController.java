package com.term.driveshare.payment;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController 
@RequestMapping ("/api/payment")
public class PaymentController {
    private PaymentService service;
    public PaymentController(PaymentService service){
        this.service = service;
    }

    @PostMapping("/pay/{bookingId}")
    public ResponseEntity<PaymentModel>pay(@PathVariable Long bookingId){
        
        return ResponseEntity.ok(service.pay(bookingId));
    }
}
