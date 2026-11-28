package com.term.driveshare.message;

import java.net.http.HttpClient;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import java.util.List;

import com.term.driveshare.user.UserService;

import jakarta.validation.Valid;

@RestController 
@RequestMapping ("/api/message")
public class MessageController {

    private MessageService service;
    private UserService userService;
    public MessageController(MessageService service,UserService userService){
        this.service = service;
        this.userService = userService;
    }

    //Create
    @PostMapping ("/send")
    public ResponseEntity<?> sendMessage(@Valid @RequestBody MessageRecord mr ){
        MessageModel message = service.sendMessage(mr);
        if(message == null){
            return new ResponseEntity<>("message failed to send",HttpStatus.BAD_REQUEST);
        }
        return new ResponseEntity<>(message,HttpStatus.OK);
    }
    //Read

    @GetMapping("/conversation/{id}")
    public ResponseEntity<List<MessageModel>> readConversation(@PathVariable Long id){
        return ResponseEntity.ok(service.readConversation(id));
    }

    //Update

    //Delete

    
    
}
