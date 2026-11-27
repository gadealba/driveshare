package com.term.driveshare.vehicle;

import org.springframework.stereotype.Service;
import com.term.driveshare.vehicle.dto.VehicleRecord;
import java.util.List;

@Service
public class VehicleService { // user builder pattern in this layer perhaps maybe the other one referring to the model class.
    private VehicleRepo repo;
    private VehicleDirector director,updateDirector;

    public VehicleService(VehicleRepo repo,VehicleDirector director,VehicleDirector updateDirector){
        this.repo = repo;
        this.director = director;
        this.updateDirector = updateDirector;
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

    //Update

    public VehicleModel update(Long id, VehicleRecord vr){
        if (id == null){ // returns if id value is null
            return null;
        }
        VehicleModel updateVehicle = getById(id); // returns null if not found in db
        if(updateVehicle == null){
            return null;
        }
        // registers the vehicleModel using the id into the director and using that instead of a clean vehicleModel
        updateDirector = new VehicleDirector(updateVehicle); 
        return repo.save(updateDirector.buildUpdateVehicle(id,vr)); //returns the updated vehicle.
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
