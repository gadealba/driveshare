package com.term.driveshare.vehicle;

import org.springframework.stereotype.Component;

@Component 
public class ConcreteVehicleBuilder implements VehicleBuilder {
    private VehicleModel v;

    public ConcreteVehicleBuilder(){v = new VehicleModel();}
    public ConcreteVehicleBuilder(VehicleModel vm){v = vm;}

    @Override
    public void buildModel(String model){
        v.setModel(model);
    }
    @Override
    public void buildMake(String make){
        v.setMake(make);
    }
    @Override
    public void buildYear(Short year){
        v.setYear(year);
    }
    @Override
    public void buildMilage(Integer milage){
        v.setMileage(milage);
    }
    @Override
    public void buildIsAvailable(Boolean isAvailable){
        v.setIsAvailable(isAvailable);
    }
    @Override
    public void buildAddressLine1(String addressLine1){
        v.setAddressLine1(addressLine1);
    }
    @Override
    public void buildAddressLine2(String addressLine2){
        v.setAddressLine2(addressLine2);
    }
    @Override
    public void buildCity(String city){
        v.setCity(city);
    }
    @Override
    public void buildState(String state){
        v.setState(state);
    }
    @Override
    public void buildCountry(String country){
        v.setCountry(country);
    }
    @Override
    public void buildZipcode(Integer zipcode){
        v.setZipcode(zipcode);
    }
    @Override
    public void buildPrice(Float price){
        v.setPrice(price);
    }
    @Override 
    public void buildOwnerId(Long ownerId){
        v.setOwnerId(ownerId);
    }
    @Override
    public VehicleModel getVehicle(){
        return v;
    }

    public void setVehicleId(Long id){
        v.setVehicleId(id);
    }
    
}

