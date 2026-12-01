package com.term.driveshare.booking;

import java.util.Optional;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;


public interface BookingRepo extends JpaRepository<BookingModel, Long> {

    boolean existsByVehicleVehicleId(Long vehicleId);

    List<BookingModel> findAllByUserUserId(Long userId);
    Optional<BookingModel>findByVehicleVehicleId(Long vehicleId);
}
