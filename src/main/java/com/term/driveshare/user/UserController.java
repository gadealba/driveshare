package com.term.driveshare.user;

import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.term.driveshare.session.CurrentUserModel;
import com.term.driveshare.session.SessionService;

import org.springframework.web.bind.annotation.RequestBody;

import jakarta.validation.Valid;

import java.util.List;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;


@RestController 
@RequestMapping("/api/users")
public class UserController {
    private UserService service;
    private PasswordRecoveryService passwordService;
    private SessionService sessionService;

    public UserController(UserService service,PasswordRecoveryService passwordService,SessionService sessionService){
        this.service = service;
        this.passwordService = passwordService;
        this.sessionService = sessionService; 
    }
    // Create
    @PostMapping("add")
     public ResponseEntity<?> createUser(@Valid @RequestBody UserModel user){ 
        
        boolean canCreate = service.createUser(user);
        if(canCreate){
            return ResponseEntity.ok("user was successfully created.");
        }
        return new ResponseEntity<>("User is already created.", HttpStatus.BAD_REQUEST);
        
    }

    // Read
    @GetMapping("getAll")
    public ResponseEntity<List<UserModel>> getAll(){
        return new ResponseEntity<>(service.getAll(),HttpStatus.OK);
    }
    @GetMapping("getById/{id}")
    public ResponseEntity<?> getById(@PathVariable Long id ){
        UserModel user = service.getById(id);
        if(user == null){
            return new ResponseEntity<>("user account does not exist.",HttpStatus.NOT_FOUND);
        }
        return new ResponseEntity<>(user,HttpStatus.OK);
    }

    //Update
    @PutMapping("updateUserById/{id}")
    public ResponseEntity<UserModel> update(@PathVariable Long id, @RequestBody UserModel user) {
        
        if(service.getById(id) == null){ // if not found then it wont update.
            return new ResponseEntity<>(user,HttpStatus.NOT_FOUND);
        }
        user.setUserId(id);
        return new ResponseEntity<>(service.update(user),HttpStatus.OK);
    }

    @PatchMapping ("/forgotPassword")
    public ResponseEntity<?> changePassword(@Valid @RequestBody PasswordAnswerRecord par ){
        CurrentUserModel currentUser = sessionService.getCurrentUserModel();
        if(currentUser == null){ // not logged in so request user to log in first.
            return new ResponseEntity<>("invalid request, please login first.",HttpStatus.BAD_REQUEST);
        }
        UserModel prevUser = service.getById(currentUser.getUserId());
        if(prevUser.getPassword().equals(par.newPassword())){ // checks if passwords have not changed.
            return new ResponseEntity<>("password was the same as previous, please try again.",HttpStatus.BAD_REQUEST);
        }

        UserModel possibleNewPassword = passwordService.passwordRecoveryquestion(par.answer(),par.newPassword()); // changes password
        if(possibleNewPassword == null){
            return new ResponseEntity<>("invalid answer, please try again.",HttpStatus.BAD_REQUEST);
        }
        return ResponseEntity.ok(possibleNewPassword);
    }
    @PatchMapping("/addBalance")
    public ResponseEntity<?> addBalance(@Valid @RequestBody AddBalanceRecord abr){
        UserModel user = service.addBalance(abr.amount());
        if(user == null){
            return new ResponseEntity<>("Please log in first",HttpStatus.BAD_REQUEST);
        }
        return ResponseEntity.ok(user);
    }

    //Delete
    @DeleteMapping("deleteById/{id}")
    public ResponseEntity<String> delete(@PathVariable Long id){
        if(service.delete(id)){
            return new ResponseEntity<>("successfully deleted user",HttpStatus.ACCEPTED);
        }
        return new ResponseEntity<>("User was not able to be deleted",HttpStatus.BAD_REQUEST);
    }
}
