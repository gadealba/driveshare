package com.term.driveshare.message;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

import com.term.driveshare.session.SessionService;
import com.term.driveshare.user.UserService;

import jakarta.validation.Valid;

@RestController 
@RequestMapping ("/api/message")
public class MessageController {

    private MessageService service;
    private SessionService sessionService;
    private UserService userService;
    public MessageController(MessageService service,SessionService sessionService,UserService userService){
        this.service = service;
        this.sessionService = sessionService;
        this.userService = userService;
    }

    //Create
    @PostMapping ("/send")
    public ResponseEntity<?> sendMessage(@Valid @RequestBody MessageRecord mr ){
        SentRecord message = service.sendMessage(mr);
        
        if(message == null){
            return new ResponseEntity<>("message failed to send.",HttpStatus.BAD_REQUEST);
        }
        if(mr.recipientId() == sessionService.getCurrentUserModel().getUserId()){
            return new ResponseEntity<>("Cannot send message to self.",HttpStatus.BAD_REQUEST);
        }
        if(userService.getById(mr.recipientId()) == null){
           return new ResponseEntity<>("recipient was not found.",HttpStatus.BAD_REQUEST);
        }
        return new ResponseEntity<>(message,HttpStatus.OK);
    }
    //Read

    @GetMapping("/conversation/{otherId}")
    public ResponseEntity<?> readConversation(@PathVariable Long otherId){
        if(service.readConversation(otherId) == null){
            return new ResponseEntity<>("please log in first to read messages.",HttpStatus.BAD_REQUEST);
        }
        if(service.readConversation(otherId).isEmpty()){
            return new ResponseEntity<>("no messages found.",HttpStatus.BAD_REQUEST);
        }
        return ResponseEntity.ok(service.readConversation(otherId));
    }

    //Update

    //Delete

    
    
}
