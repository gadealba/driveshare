package com.term.driveshare.session;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

public record SessionRecord(
    @NotBlank (message = "email cannot be empty")
    @Email (message = "invalid Email format please try again.")
    String email,
    @NotBlank(message = "password cannot be empty.")
    String password
) {}
