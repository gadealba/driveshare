package com.term.driveshare.watch;

import org.springframework.stereotype.Service;

import com.term.driveshare.session.CurrentUserModel;
import com.term.driveshare.vehicle.VehicleModel;
import com.term.driveshare.vehicle.VehicleRepo;

import java.util.List;
import java.util.ArrayList;

@Service 
public class WatchService {
    private WatchRepo repo;
    private VehicleRepo vehicleRepo;
    public WatchService(WatchRepo repo,VehicleRepo vehicleRepo){
        this.repo = repo;
        this.vehicleRepo = vehicleRepo;
    }

    public WatchModel createWatch(WatchRecord wr){
        Long currentUserId = CurrentUserModel.getInstance().getUserId();
        if(currentUserId == null){
            return null;
        }
        if(repo.existsByUserIdAndVehicleId(currentUserId, wr.vehicleId())){
            throw new IllegalStateException("Already watching Vehicle");
        }
        WatchModel watch = new WatchModel();
        watch.setUserId(currentUserId);
        watch.setVehicleId(wr.vehicleId());
        watch.setWatchAvailability(wr.watchAvailability());
        watch.setTargetPrice(wr.targetPrice());
        return repo.save(watch);
    }


    public WatchModel watchVehicle(Long vehicleId){
        Long userId =CurrentUserModel.getInstance().getUserId();
        if (userId == null){
            return null;
        }
        if(repo.existsByUserIdAndVehicleId(userId,vehicleId)){
            throw new IllegalStateException("Already watching");
        }

        WatchModel watch = new WatchModel();
        watch.setUserId(userId);
        watch.setVehicleId(vehicleId);
        watch.setWatchAvailability(true);
        // watch.setTargetPrice();
        return repo.save(watch);
    }
    public List<VehicleModel> getAll(Long userId){
        List<WatchModel> watches = repo.findAllByUserId(userId); // gets list of watches associated with userId.
        List<VehicleModel> list = new ArrayList<>();
        if(watches == null){ // no watches found for the user so nothing gets returned.
            return list;
        }
        
        for (WatchModel watch : watches){
            //for each watch in the list, grab the vehicle id and use it to find that vehicle in the database.
            list.add(vehicleRepo.findById(watch.getVehicleId()).orElse(null));
        }
        return list;
        
    }
}
