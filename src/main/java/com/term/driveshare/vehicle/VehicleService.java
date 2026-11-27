package com.term.driveshare.vehicle;

import org.springframework.stereotype.Service;

import com.term.driveshare.vehicle.dto.VehicleRecord;

@Service
public class VehicleService { // user builder pattern in this layer perhaps maybe the other one referring to the model class.
    private VehicleRepo repo;
    private VehicleDirector director;

    public VehicleService(VehicleRepo repo,VehicleDirector director){
        this.repo = repo;
        this.director = director;
    }
    
    //Create
    public VehicleModel create(VehicleRecord vr){
       return repo.save(director.createVehicle(vr));
    }

    //Read

    //Update

    //Delete
}
