package com.term.driveshare.vehicle;

import com.github.cliftonlabs.json_simple.JsonObject;


public class VehicleDirector {

    public VehicleModel createVehicle(JsonObject json,ConcreteVehicleBuilder vb){
        return vb.create(json);
    }
}
