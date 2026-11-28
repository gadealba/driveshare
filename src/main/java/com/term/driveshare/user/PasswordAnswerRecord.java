package com.term.driveshare.user;

import jakarta.validation.constraints.NotBlank;

public record PasswordAnswerRecord(
    @NotBlank (message ="answer cannot be empty")
    String answer,
    @NotBlank(message = "newPassword cannot be empty")
    String newPassword
){}
