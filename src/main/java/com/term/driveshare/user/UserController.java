package com.term.driveshare.user;

import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.RequestBody;
import com.term.driveshare.Status;


@RestController 
@RequestMapping("/api/users")
public class UserController {
    private UserService service;

    public UserController(UserService service){
        this.service = service;
    }

    @PostMapping("adduser")
     public Status createUser(@RequestBody UserModel user){
        if (service.createUser(user)){
            return Status.SUCCESSFUL;
        }
        return Status.RQUEST_FAILED;
    }
}
