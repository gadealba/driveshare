package com.term.driveshare.message;

import java.time.LocalDateTime;

import com.term.driveshare.user.UserModel;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data @Entity @Table(name = "messages")

public class MessageModel {
    @Id @GeneratedValue (strategy = GenerationType.AUTO)
    private Long messageId;

    @ManyToOne
    @JoinColumn(name = "senderId")
    private UserModel sender;

    @ManyToOne
    @JoinColumn(name = "receiverId")
    private UserModel receiver;
    @NotBlank (message = "connect cannot be empty.")
    private String content;
    private LocalDateTime sentAt;
    
@PrePersist
    public void prePersist() { // jpa will auto save date for this message.
        sentAt = LocalDateTime.now();
    }
}
