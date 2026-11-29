package com.term.driveshare.watch;

import com.term.driveshare.vehicle.VehicleModel;

public interface WatchObserver {
    void update(VehicleModel vehicle,String eventType);
}
