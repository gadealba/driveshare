package com.term.driveshare.booking;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.term.driveshare.session.CurrentUserModel;

@RestController 
@RequestMapping ("/api/booking")
public class BookingController {
    private BookingService service;
    public BookingController(BookingService service){
        this.service = service;
    }

    @PostMapping("/book/{vehicleId}")
    public ResponseEntity<?> bookVehicle( @PathVariable Long vehicleId,@RequestBody BookingRecord br){
        try{
            BookingModel booking = service.bookVehicle(vehicleId,br);
            if(booking == null){
                return new ResponseEntity<>("Please log in before booking",HttpStatus.BAD_REQUEST);
            }
            return ResponseEntity.ok(booking);
        }
        catch(IllegalStateException e){
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }
    @GetMapping ("/getAll")
    public ResponseEntity<?> listBookings(){
        Long userId = CurrentUserModel.getInstance().getUserId();
        if(userId == null){ // if not logged in let the user know.
            return new ResponseEntity<>("please log in first", HttpStatus.BAD_REQUEST);
        }
        return ResponseEntity.ok(service.getAll(userId)); // returns List<> of bookings associated with the logged in userId.

    }
    @DeleteMapping("/deleteById/{vehicleId}")
    public ResponseEntity<?> returnVehicle(@PathVariable Long vehicleId){
        if(service.returnVehicle(vehicleId)){
            return new ResponseEntity<>("Booking successfully finished.",HttpStatus.ACCEPTED);
        }
        return new ResponseEntity<>("vehicle was not found or not booked yet",HttpStatus.BAD_REQUEST);
        
    }
}
