package com.term.driveshare.vehicle;


public interface VehicleBuilder {
      void buildModel(String model);
      void buildMake(String make);
      void buildYear(Short year);
      void buildMilage(Integer mileage);
      void buildIsAvailable(Boolean isAvailable);
      void buildAddressLine1(String addressLine1);
      void buildAddressLine2(String addressLine2);
      void buildCity(String city);
      void buildState(String state);
      void buildCountry(String country);
      void buildZipcode(Integer zipcode);
      void buildPrice(Float price);
      void buildOwnerId(Long ownerId);
    
    VehicleModel getVehicle();
}
