package com.term.driveshare.watch;


import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.term.driveshare.session.CurrentUserModel;

@RestController 
@RequestMapping ("/api/watch")
public class WatchController {

    private WatchService service;
    public WatchController(WatchService service){
        this.service = service;
    }
    @PostMapping("/add/")
    public ResponseEntity<WatchModel> createWatch(@RequestBody WatchRecord wr){
        return ResponseEntity.ok(service.createWatch(wr));
    }
    @GetMapping ("/getAll")
    public ResponseEntity<?> getAll(){
        Long userId = CurrentUserModel.getInstance().getUserId();
        if (userId == null){
            return new ResponseEntity<>("Log in first please.",HttpStatus.BAD_REQUEST);
        }
        return ResponseEntity.ok(service.getAll(userId));
    }
}
