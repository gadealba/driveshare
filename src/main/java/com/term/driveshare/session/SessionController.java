package com.term.driveshare.session;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController  
@RequestMapping("/api/session")
public class SessionController {
    private SessionService service;
    public SessionController(SessionService service){
        this.service = service;
    }

    @PostMapping("/login") 
    public ResponseEntity<?> login(@RequestBody SessionRecord sr){
        CurrentUserRecord currentUser = service.login(sr);
        if (currentUser == null){
            return new ResponseEntity<>("Login attempt Unsuccessful",HttpStatus.BAD_REQUEST); // user not found
        }
        if(currentUser.currentUserId()== -1){ // if user is already logged in and another attempts to login on same device.
            return new ResponseEntity<>("User is already logged in",HttpStatus.BAD_REQUEST);
        }
        return new ResponseEntity<>(currentUser,HttpStatus.OK);
    }
    @PostMapping("/logout")
    public ResponseEntity<String> logout(){
        service.logout();
        return ResponseEntity.ok("Successfully logged out");
    }
    @GetMapping()
    public ResponseEntity<?> getCurrentUser(){
      if(service.getCurrentUser() == null){
        return new ResponseEntity<>("user is not logged in",HttpStatus.BAD_REQUEST);
      }
      return new ResponseEntity<>(service.getCurrentUser(),HttpStatus.OK);
    }
}
