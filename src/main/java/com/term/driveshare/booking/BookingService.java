package com.term.driveshare.booking;

import org.springframework.stereotype.Service;

import com.term.driveshare.notification.NotificationService;
import com.term.driveshare.session.CurrentUserModel;
import com.term.driveshare.user.UserModel;
import com.term.driveshare.user.UserRepo;
import com.term.driveshare.vehicle.VehicleModel;
import com.term.driveshare.vehicle.VehicleRepo;

import java.time.LocalDateTime;
import java.util.List;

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
    public BookingModel bookVehicle(Long vehicleId,BookingRecord br){
        if(repo.existsByVehicleVehicleId(vehicleId)){
            throw new IllegalStateException("Vehicle already booked.");
        }
        //checking if user is logged in.
        if(CurrentUserModel.getInstance().getUserId() == null){
            return null;
        }
        if(br.endTime().isBefore(br.startTime())){
            throw new IllegalStateException("Rental cannot start after end time indicated.");
        }
        //start date or end date is before today.
        if(br.startTime().isBefore(LocalDateTime.now()) || br.endTime().isBefore(LocalDateTime.now())){
            throw new IllegalStateException("dates are before today thus cannot be booked.");
        }
        VehicleModel vehicle = vehicleRepo.findById(vehicleId).orElse(null);
        if(vehicle == null){
            
            throw new IllegalStateException("cannot find vehicle while trying to book.");
        }
        //if its not available, cannot be booked as it is already booked.
        if(!vehicle.getIsAvailable()){
            throw new IllegalStateException("vehicle is already booked.");
        }
        UserModel currentUser = userRepo.findById(CurrentUserModel.getInstance().getUserId()).orElse(null);
        
        BookingModel booking = new BookingModel();
        //sets information about booking.
        booking.setStartTime(br.startTime());
        booking.setEndTime(br.endTime());
        booking.setUser(currentUser);
        booking.setVehicle(vehicle);
        
        vehicle.setIsAvailable(Boolean.FALSE); // booked so now not available.
        vehicleRepo.save(vehicle);

        notifyService.vehicleBooked(currentUser,vehicleId);

        return repo.save(booking);
    }   

    //Read
    public List<BookingModel> getAll(Long userId){
        List<BookingModel> list = repo.findAllByUserUserId(userId);
        return list;
    }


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
