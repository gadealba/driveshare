package com.term.driveshare.user;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record AddBalanceRecord(
    @NotNull (message = "amount cannot be empty.")
    @Positive (message = "amount cannot be zero.")
    Double amount
){}
