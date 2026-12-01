package com.term.driveshare.notification;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.term.driveshare.session.CurrentUserModel;

@RestController 
@RequestMapping ("/api/notification")
public class NotificationController {
    private NotificationService service;

    public NotificationController(NotificationService service){
        this.service = service;
    }

    @PostMapping("/request/{vehicleId}")
    public ResponseEntity<?> requestVehicle(@PathVariable Long vehicleId) {
        NotificationModel notification = service.requestVehicle(vehicleId);
        if(notification == null){
            return new ResponseEntity<>("please log in first",HttpStatus.BAD_REQUEST);
        }
        return ResponseEntity.ok(notification);
    }

    @PostMapping("/accept/{notificationId}")
    public ResponseEntity<?> acceptRequest(@PathVariable Long notificationId) {
        return ResponseEntity.ok(service.acceptRequest(notificationId));
    }
    @PostMapping("/reject/{notificationId}")
    public ResponseEntity<?> rejectRequest(@PathVariable Long notificationId) {
        return ResponseEntity.ok(service.rejectRequest(notificationId));
    }

    @GetMapping ("/myNotifications")
    public ResponseEntity<?> myNotifications() {
    Long userId = CurrentUserModel.getInstance().getUserId();
    if(userId == null)
        return new ResponseEntity<>("please sign in first to get notifications",HttpStatus.BAD_REQUEST);

    return ResponseEntity.ok(service.getNotifications(userId));
    }
    @DeleteMapping("/deleteById/{notificationId}")
    public ResponseEntity<?> deleteNotification(@PathVariable Long notificationId){
        Long userId = CurrentUserModel.getInstance().getUserId();
        if(userId == null){
            return new ResponseEntity<>("please sign in first to get notifications",HttpStatus.BAD_REQUEST);
        }
        return ResponseEntity.ok(service.deleteNotification(userId,notificationId));
    }

}
