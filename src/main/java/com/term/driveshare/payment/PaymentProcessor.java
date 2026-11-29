package com.term.driveshare.payment;

public interface PaymentProcessor {
    PaymentModel processPayment (Long BookingId);
}
