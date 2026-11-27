package com.term.driveshare.vehicle;


public interface VehicleBuilder {
      void buildModel(String model);
      void buildMake(String make);
      void buildYear(short year);
      void buildMilage(int mileage);
      void buildIsAvailable(boolean isAvailable);
      void buildAddressLine1(String addressLine1);
      void buildAddressLine2(String addressLine2);
      void buildCity(String city);
      void buildState(String state);
      void buildCountry(String country);
      void buildZipcode(short zipcode);
      void buildPrice(float price);
    
    VehicleModel getVehicle();
}
