package com.term.driveshare.vehicle;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import java.util.List;

import com.term.driveshare.vehicle.dto.VehicleRecord;
import com.term.driveshare.vehicle.dto.VehicleSearchRecord;

import jakarta.validation.Valid;

@RestController 
@RequestMapping ("/api/vehicles")
public class VehicleController {
    private VehicleService service;

    public VehicleController(VehicleService service){this.service = service; }


    //Create
    @PostMapping ("/create")
    public ResponseEntity<VehicleModel> createVehicle(@Valid @RequestBody VehicleRecord vr){
        return ResponseEntity.ok(service.create(vr));
    }
    //Read
    @GetMapping ("/getAll")
    public ResponseEntity<List<VehicleModel>> listVehicles(){
        return ResponseEntity.ok(service.getAll());
    }
    @GetMapping("/getById/{id}")
    public ResponseEntity <?> getById(@PathVariable Long id){
        VehicleModel vm = service.getById(id);
        if(vm == null){
            return new ResponseEntity<>("Vehicle not found",HttpStatus.NOT_FOUND);
        }
        return ResponseEntity.ok(vm);
    }


    @GetMapping("/search")
    public ResponseEntity<?>search(
        @RequestParam(required = false)
        Boolean available,
        @RequestParam(required = false)
        String city,
        @RequestParam(required = false)
        String state,
        @RequestParam(required = false)
        Float maxPrice){
            List<VehicleModel> vehicles = service.search(new VehicleSearchRecord(available,city,state,maxPrice));
            if(vehicles == null){
                return new ResponseEntity<>("Error has occurred please try again.",HttpStatus.BAD_REQUEST);
            }
            if(vehicles.isEmpty()){
                return ResponseEntity.ok("No vehicles found.");
            }
        return ResponseEntity.ok(vehicles);
        }

    //Update
    @PutMapping ("/updateById/{id}")
    public ResponseEntity<?> updateById(@PathVariable Long id,@Valid @RequestBody VehicleRecord vr){
        VehicleModel vm = service.update(id,vr);
        if (vm == null){
            return new ResponseEntity<>("Vehicle not found",HttpStatus.NOT_FOUND);
        }
        return ResponseEntity.ok(vm);
    }


    //Delete
    @DeleteMapping ("/deleteById/{id}")
    public ResponseEntity<String> delete(@PathVariable Long id){
        if(service.delete(id)){
            return ResponseEntity.ok("Vehicle was successfully deleted.");
        }
        return new ResponseEntity<>("Vehicle was not able to be deleted",HttpStatus.BAD_REQUEST);
    }
}
