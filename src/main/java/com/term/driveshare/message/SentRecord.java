package com.term.driveshare.message;

import java.time.LocalDateTime;

public record SentRecord(
    Long messageId,
    Long senderId,
    Long receiverId,
    String content,
    LocalDateTime sentby

) {}
