package com.term.driveshare.watch;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

public interface WatchRepo extends JpaRepository<WatchModel,Long>{
        

    List<WatchModel>findByVehicleId(Long vehicleId);

    List<WatchModel>
        findByUserId(Long userId);

    boolean existsByUserIdAndVehicleId(
            Long userId,
            Long vehicleId);
    List<WatchModel> findAllByUserId(Long userId);
}

