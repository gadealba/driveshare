package com.term.driveshare.payment;

import org.springframework.stereotype.Service;

import com.term.driveshare.notification.NotificationService;

@Service 
public class PaymentService {
    private PaymentProcessor paymentProcessor;
    private NotificationService notifyService;
    public PaymentService(PaymentProxy paymentProcessor,NotificationService notifyService){
        this.paymentProcessor = paymentProcessor;
        this.notifyService = notifyService;
    }
    public PaymentModel pay(Long bookingId){
        PaymentModel payment = paymentProcessor.processPayment(bookingId);
        notifyService.paymentRecieved(payment);
        notifyService.paymentSent(payment);
        
        return payment;
    }
    
}
