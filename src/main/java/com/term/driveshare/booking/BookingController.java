package com.term.driveshare.booking;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController 
@RequestMapping ("/api/booking")
public class BookingController {
    private BookingService service;
    public BookingController(BookingService service){
        this.service = service;
    }

    @PostMapping("/book/{vehicleId}")
    public ResponseEntity<?> bookVehicle( @PathVariable Long vehicleId){
        try{
            BookingModel booking = service.bookVehicle(vehicleId);
            if(booking == null){
                return new ResponseEntity<>("Please log in before booking",HttpStatus.BAD_REQUEST);
            }
            return ResponseEntity.ok(booking);
        }
        catch(IllegalStateException e){
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }
    @DeleteMapping("/deleteById/{vehicleId}")
    public ResponseEntity<?> returnVehicle(@PathVariable Long vehicleId){
        if(service.returnVehicle(vehicleId)){
            return new ResponseEntity<>("Booking successfully finished.",HttpStatus.ACCEPTED);
        }
        return new ResponseEntity<>("vehicle was not found or not booked yet",HttpStatus.BAD_REQUEST);
        
    }
}
