package com.term.driveshare.message;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record MessageRecord(
    @NotNull (message = "sender Id cannot be null")
    Long senderId,
    @NotNull (message = "recipient Id cannot be null")
    Long recipientId,
    @NotBlank (message = "message cannot be empty.")
    String content
) {}
