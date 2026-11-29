package com.term.driveshare.payment;

import org.springframework.stereotype.Service;

import com.term.driveshare.booking.BookingModel;
import com.term.driveshare.booking.BookingRepo;
import com.term.driveshare.session.CurrentUserModel;
import com.term.driveshare.user.UserModel;
import com.term.driveshare.vehicle.VehicleModel;


@Service 
public class PaymentProxy implements PaymentProcessor {

    private PaymentConcreteProcessor processor;
    private BookingRepo bookingRepo;
    public PaymentProxy(PaymentConcreteProcessor processor, BookingRepo bookingRepo){
        this.processor = processor;
        this.bookingRepo = bookingRepo;
    }
    @Override 
    public PaymentModel processPayment(Long bookingId){
        Long currentUser = CurrentUserModel.getInstance().getUserId();
        if(currentUser == null){
            throw new IllegalStateException("Must be logged in");
        }
        BookingModel booking = bookingRepo.findById(bookingId).orElseThrow();
        UserModel renter = booking.getUser();
        VehicleModel vehicle = booking.getVehicle();
        if(renter.getBalance() < vehicle.getPrice()){
        throw new IllegalStateException("Insufficient balance");
}
        
        return processor.processPayment(bookingId);
    }
}
