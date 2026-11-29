package com.term.driveshare.booking;

import org.springframework.stereotype.Service;

import com.term.driveshare.notification.NotificationService;
import com.term.driveshare.session.CurrentUserModel;
import com.term.driveshare.user.UserModel;
import com.term.driveshare.user.UserRepo;
import com.term.driveshare.vehicle.VehicleModel;
import com.term.driveshare.vehicle.VehicleRepo;

@Service 
public class BookingService {
    BookingRepo repo;
    UserRepo userRepo;
    VehicleRepo vehicleRepo;
    NotificationService notifyService;
    public BookingService(BookingRepo repo,UserRepo userRepo,VehicleRepo vehicleRepo,NotificationService notifyService){
        this.repo = repo;
        this.userRepo = userRepo;
        this.vehicleRepo = vehicleRepo;
        this.notifyService = notifyService;
    }
    
    //Create
    public BookingModel bookVehicle(Long vehicleId){
        if(repo.existsByVehicleVehicleId(vehicleId)){
            throw new IllegalStateException("Vehicle already booked.");
        }
        if(CurrentUserModel.getInstance().getUserId() == null){
            return null;
        }

        UserModel currentUser = userRepo.findById(CurrentUserModel.getInstance().getUserId()).orElse(null);
        VehicleModel vehicle = vehicleRepo.findById(vehicleId).orElse(null);
        if(!vehicle.getIsAvailable()){
            throw new IllegalStateException("Vehicle is already booked.");
        }
        BookingModel booking = new BookingModel();
        booking.setUser(currentUser);
        booking.setVehicle(vehicle);
        
        vehicle.setIsAvailable(Boolean.FALSE); // booked so now not available.
        vehicleRepo.save(vehicle);
        return repo.save(booking);
    }   

    //Read



    //Update

    public boolean returnVehicle(Long bookingId){
        BookingModel booking = repo.findById(bookingId).orElseThrow();
        VehicleModel vehicle = vehicleRepo.findById(booking.getVehicle().getVehicleId()).orElseThrow();
        vehicle.setIsAvailable(Boolean.TRUE);
        vehicleRepo.save(vehicle);

        repo.delete(booking);
        notifyService.vehicleBecameAvailable(vehicle);
        return true;
    }

    // public boolean deleteById (Long vehicleId){
    //     if(repo.existsByVehicleVehicleId(vehicleId)){
    //         repo.deleteById(vehicleId);
    //         return true;
    //     }
    //     return false;
    // }
}
