package com.term.driveshare.vehicle;



import org.springframework.stereotype.Component;

import com.term.driveshare.vehicle.dto.VehicleRecord;

@Component 
public class VehicleDirector {
    private ConcreteVehicleBuilder vb;
    public VehicleDirector(){this.vb = new ConcreteVehicleBuilder();}
    public VehicleDirector(VehicleModel vm){this.vb = new ConcreteVehicleBuilder(vm);}

    public VehicleModel createVehicle(VehicleRecord record){
        //vb.build blah blah blah from record.getblahblah
        vb.buildModel(record.model());
        vb.buildMake(record.make());
        vb.buildYear(record.year());
        vb.buildMilage(record.mileage());
        vb.buildIsAvailable(record.isAvailable());
        vb.buildAddressLine1(record.addressLine1());
        vb.buildCity(record.city());
        vb.buildState(record.state());
        vb.buildCountry(record.country());
        vb.buildZipcode(record.zipcode());
        vb.buildAddressLine2(record.addressLine2());
        vb.buildPrice(record.price());
        vb.buildOwnerId(record.ownerId());


        return vb.getVehicle();
    }

    public VehicleModel buildUpdateVehicle(Long id,VehicleRecord record){
        //should check if its not blank so it doesnt "erase the info".
        vb.setVehicleId(id);

        if(record.mileage() != 0)
            vb.buildMilage(record.mileage());

        vb.buildIsAvailable(record.isAvailable()); // might make this a stand alone function to make things faster.

        if(record.addressLine1() != null && !record.addressLine1().isEmpty())
            vb.buildAddressLine1(record.addressLine1());
        if(record.city() != null && !record.city().isEmpty())
            vb.buildCity(record.city());
        if(record.state() != null && !record.state().isEmpty())
            vb.buildState(record.state());
        if(record.country() != null && !record.country().isEmpty())
            vb.buildCountry(record.country());
        if(record.zipcode()!=0)
            vb.buildZipcode(record.zipcode());
        if(record.addressLine2() != null)
            vb.buildAddressLine2(record.addressLine2());
        if(record.price() > 0)
            vb.buildPrice(record.price());
        if(record.ownerId()!=null && record.ownerId() >= 0L)
            vb.buildOwnerId(record.ownerId());

        return vb.getVehicle();
    }
}
