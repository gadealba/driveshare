package com.term.driveshare.booking;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

public interface BookingRepo extends JpaRepository<BookingModel, Long> {

    boolean existsByVehicleVehicleId(Long vehicleId);

    Optional<BookingModel>findByVehicleVehicleId(Long vehicleId);
}
