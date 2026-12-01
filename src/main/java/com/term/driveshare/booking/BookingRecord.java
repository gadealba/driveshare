package com.term.driveshare.booking;

import java.time.LocalDateTime;

public record BookingRecord(
    LocalDateTime startTime,
    LocalDateTime endTime
) {

}
