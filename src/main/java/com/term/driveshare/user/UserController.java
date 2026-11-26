package com.term.driveshare.user;

import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.RequestBody;
import com.term.driveshare.Status;
import com.term.driveshare.exceptions.RepositoryException;
import java.util.List;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.DeleteMapping;


@RestController 
@RequestMapping("/api/users")
public class UserController {
    private UserService service;

    public UserController(UserService service){
        this.service = service;
    }
    // Create
    @PostMapping("adduser")
     public Status createUser(@RequestBody UserModel user){ // service should handle business logic of what to send back to user. 
        try{
            if (service.createUser(user)){
                return Status.SUCCESSFUL;
            }
            return Status.ERROR;
        }catch(RepositoryException re){
            return Status.RQUEST_FAILED;
        }
    }

    // Read
    @GetMapping("/getAll")
    public List<UserModel> getAll(){
        return service.getAll();
    }
    @GetMapping("/getById/{id}")
    public <Optional>UserModel getById(@PathVariable Long id ){
        return service.getById(id);
    }

    //Update
    @PutMapping("udpateUserById/{id}")
    public UserModel update(@PathVariable Long id, @RequestBody UserModel user) {
       return service.update(user);
    }
    //Delete
    @DeleteMapping("DeleteById/{id}")
    public Status delete(@PathVariable Long id){
        if(service.delete(id)){
            return Status.SUCCESSFUL;
        }
        return Status.RQUEST_FAILED;
    }
}
