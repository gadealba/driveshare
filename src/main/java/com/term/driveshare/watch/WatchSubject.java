package com.term.driveshare.watch;

import com.term.driveshare.vehicle.VehicleModel;

public interface WatchSubject {
    void update(VehicleModel vehicle,String eventType);
}
