package com.term.driveshare.vehicle;

import org.springframework.data.domain.Example;
import org.springframework.data.domain.ExampleMatcher;
import org.springframework.stereotype.Service;

import com.term.driveshare.notification.NotificationService;
import com.term.driveshare.vehicle.dto.VehicleRecord;
import com.term.driveshare.vehicle.dto.VehicleSearchRecord;

import java.util.List;


@Service
public class VehicleService { // user builder pattern in this layer perhaps maybe the other one referring to the model class.
    private VehicleRepo repo;
    private static VehicleDirector director;
    private VehicleDirector updateDirector;
    private NotificationService notifyService;

    public VehicleService(VehicleRepo repo,VehicleDirector d,VehicleDirector updateDirector,NotificationService notifyService){
        this.repo = repo;
        director = d;
        this.updateDirector = updateDirector;
        this.notifyService = notifyService;
    }
    
    //Create
    public VehicleModel create(VehicleRecord vr){
       return repo.save(director.createVehicle(vr));
    }

    //Read
    public List<VehicleModel> getAll(){
        return repo.findAll();
    }
    public VehicleModel getById(Long id){
        if(id == null){
            return null;
        }
        return repo.findById(id).orElse(null);
    }
    public List<VehicleModel> search(VehicleSearchRecord vsr){
        VehicleModel probe = new VehicleModel();
        if(vsr.isAvailable()!= null){
            probe.setIsAvailable(vsr.isAvailable());
        }
        if(vsr.city()!= null){
            probe.setCity(vsr.city());
        }
        if(vsr.state()!= null){
            probe.setState(vsr.state());
        }
        ExampleMatcher matcher = ExampleMatcher.matching().withIgnoreNullValues();
        return repo.findAll(Example.of(probe,matcher));

    }

    //Update

    public VehicleModel update(Long vehicleId, VehicleRecord vr){
        if (vehicleId == null){ // returns if id value is null
            return null;
        }
        VehicleModel updateVehicle = getById(vehicleId); // returns null if not found in db
        if(updateVehicle == null){
            return null;
        }

        Float oldPrice = updateVehicle.getPrice();
        Boolean oldAvailability = updateVehicle.getIsAvailable();
        // registers the vehicleModel using the id into the director and using that instead of a clean vehicleModel
        updateDirector = new VehicleDirector(updateVehicle);
        updateVehicle = updateDirector.buildUpdateVehicle(vehicleId, vr);
        repo.save(updateVehicle);
        if(updateVehicle.getPrice() < oldPrice){ // should send notifactions to user that vehicle prices have dropped.
            notifyService.checkPricetarget(updateVehicle);
        }
        if(!oldAvailability && updateVehicle.getIsAvailable()){
            notifyService.vehicleBecameAvailable(updateVehicle);
        }
        return updateVehicle; //returns the updated vehicle.
    }


    //Delete
    public boolean delete(Long id){
        if (!repo.existsById(id)){
            return false;
        }
        repo.deleteById(id);
        return true;
    }
}
