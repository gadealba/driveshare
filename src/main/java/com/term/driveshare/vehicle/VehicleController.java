package com.term.driveshare.vehicle;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.term.driveshare.vehicle.dto.VehicleRecord;

import jakarta.validation.Valid;

@RestController 
@RequestMapping ("/api/vehicles")
public class VehicleController {
    private VehicleService service;

    public VehicleController(VehicleService service){this.service = service; }
    //Create pass in the JSON object to create the vehcile using the service's access to the director.

    public ResponseEntity<VehicleModel> createVehicle(@Valid @RequestBody VehicleRecord vr){
        return ResponseEntity.ok(service.create(vr));
    }
    //Read

    //Update

    //Delete
}
