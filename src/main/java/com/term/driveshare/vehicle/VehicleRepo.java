package com.term.driveshare.vehicle;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface VehicleRepo extends JpaRepository <VehicleModel,Long> {

List<VehicleModel> findByIsAvailable(Boolean isAvailable);
List<VehicleModel> findByCityAndIsAvailable(String City, Boolean IsAvailable);

@Query("""
    SELECT v
    FROM VehicleModel v
    WHERE
    (:available IS NULL
    OR v.isAvailable = :available)
    AND
    (:city IS NULL
    OR v.city = :city)
    AND
    (:state IS NULL
    OR v.state = :state)
    AND
    (:maxPrice IS NULL
    OR v.price <= :maxPrice)
""")
List<VehicleModel> searchVehicles(Boolean available,String city,String state,Float maxPrice);
}
