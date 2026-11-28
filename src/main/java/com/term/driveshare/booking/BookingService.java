package com.term.driveshare.booking;

import org.springframework.stereotype.Service;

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
    public BookingService(BookingRepo repo,UserRepo userRepo,VehicleRepo vehicleRepo){
        this.repo = repo;
        this.userRepo = userRepo;
        this.vehicleRepo = vehicleRepo;
    }
    public BookingModel bookVehicle(Long vehicleId){
        if(repo.existsByVehicleVehicleId(vehicleId)){
            throw new IllegalStateException("Vehicle already booked.");
        }
        if(CurrentUserModel.getInstance().getUserId() == null){
            System.out.println("\n\n\nIM INSIDE SO THIS MEANS THAT CURRENT INSTANDCE IS NULL!\n\n\n");
            return null;
        }
        UserModel currentUser = userRepo.findById(CurrentUserModel.getInstance().getUserId()).orElse(null);
        VehicleModel vehicle = vehicleRepo.findById(vehicleId).orElse(null);
        BookingModel booking = new BookingModel();
        booking.setUser(currentUser);
        booking.setVehicle(vehicle);

        return repo.save(booking);
    }   
    public boolean deleteById (Long vehicleId){
        if(repo.existsByVehicleVehicleId(vehicleId)){
            repo.deleteById(vehicleId);
            return true;
        }
        return false;
    }
}
