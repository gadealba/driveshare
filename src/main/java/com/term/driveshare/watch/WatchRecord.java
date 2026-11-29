package com.term.driveshare.watch;

public record WatchRecord(
    Long vehicleId,
    Boolean watchAvailability,
    Float targetPrice
){}
