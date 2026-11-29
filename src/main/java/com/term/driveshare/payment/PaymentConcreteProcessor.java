package com.term.driveshare.payment;

import org.springframework.stereotype.Service;

import com.term.driveshare.booking.BookingModel;
import com.term.driveshare.booking.BookingRepo;
import com.term.driveshare.user.UserModel;
import com.term.driveshare.user.UserRepo;
import com.term.driveshare.vehicle.VehicleModel;
import com.term.driveshare.vehicle.VehicleRepo;

@Service 
public class PaymentConcreteProcessor implements PaymentProcessor {
    private PaymentRepo repo;
    private UserRepo userRepo;
    private VehicleRepo vehicleRepo;
    private  BookingRepo bookingRepo;

    public PaymentConcreteProcessor( PaymentRepo repo,UserRepo userRepo,VehicleRepo vehicleRepo,BookingRepo bookingRepo){
        this.repo = repo;
        this.userRepo = userRepo;
        this.vehicleRepo = vehicleRepo;
        this.bookingRepo = bookingRepo;
    }
    @Override
    public PaymentModel processPayment(Long bookingId){

        //grabbing information from the booking found in the database.
        BookingModel booking = bookingRepo.findById(bookingId).orElseThrow();
        UserModel renter = userRepo.findById(booking.getUser().getUserId()).orElseThrow();
        VehicleModel vehicle = vehicleRepo.findById(booking.getVehicle().getVehicleId()).orElseThrow();
        UserModel owner = userRepo.findById(vehicle.getOwnerId()).orElseThrow();
        Float amount = vehicle.getPrice();

        //exchanging amount.
        renter.setBalance(renter.getBalance() - amount);
        owner.setBalance(owner.getBalance()+amount);
        userRepo.save(renter);
        userRepo.save(owner);

        //saving into the database.
        PaymentModel receipt = new PaymentModel();
        receipt.setPayerId(renter.getUserId());
        receipt.setReceiverId(owner.getUserId());
        receipt.setVehicleId(vehicle.getVehicleId());
        receipt.setAmount(amount);
        return repo.save(receipt);
    }


}
