package com.term.driveshare.watch;

import org.springframework.stereotype.Service;

import com.term.driveshare.session.CurrentUserModel;

@Service 
public class WatchService {
    private WatchRepo repo;
    public WatchService(WatchRepo repo){
        this.repo = repo;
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


    // public WatchModel watchVehicle(Long vehicleId){
    //     Long userId =CurrentUserModel.getInstance().getUserId();

    //     if(repo.existsByUserIdAndVehicleId(userId,vehicleId)){
    //         throw new IllegalStateException("Already watching");
    //     }

    //     WatchModel watch = new WatchModel();

    //     watch.setUserId(userId);

    //     watch.setVehicleId(vehicleId);

    //     watch.setWatchAvailability(true);
    //     watch.setTargetPrice();

    //     return repo.save(watch);
    // }
}
