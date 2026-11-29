package com.term.driveshare.notification;

import org.springframework.stereotype.Service;

import com.term.driveshare.payment.PaymentModel;
import com.term.driveshare.session.CurrentUserModel;
import com.term.driveshare.user.UserModel;
import com.term.driveshare.user.UserRepo;
import com.term.driveshare.vehicle.VehicleModel;
import com.term.driveshare.vehicle.VehicleRepo;
import com.term.driveshare.watch.WatchModel;
import com.term.driveshare.watch.WatchRepo;

import java.util.List;

@Service 
public class NotificationService {
    private NotificationRepo repo;
    private UserRepo userRepo;
    private VehicleRepo vehicleRepo;
    private WatchRepo watchRepo;

    public NotificationService(NotificationRepo repo,UserRepo userRepo,VehicleRepo vehicleRepo,WatchRepo watchRepo){
        this.repo = repo;
        this.userRepo = userRepo;
        this.vehicleRepo = vehicleRepo;
        this.watchRepo = watchRepo;
    }

    public NotificationModel requestVehicle(Long vehicleId){
        Long senderId = CurrentUserModel.getInstance().getUserId();
        if(senderId == null){
            return null;
        }
        UserModel sender = userRepo.findById(senderId).orElse(null);
        VehicleModel vehicle = vehicleRepo.findById(vehicleId).orElse(null);
        UserModel owner = userRepo.findById(vehicle.getOwnerId()).orElse(null);
        NotificationModel notification = new NotificationModel();
        notification.setSender(sender);
        notification.setReceiver(owner);
        notification.setVehicle(vehicle);
        notification.setContent(sender.getUsername()+"would like to book your "+vehicle.getYear()+" "+vehicle.getMake()+" "+vehicle.getModel()+ ". \n");
        notification.setStatus(NotificationStatus.PENDING);

        return repo.save(notification);
    }

    public NotificationModel acceptRequest(Long notificationId){
        NotificationModel notification = repo.findById(notificationId).orElse(null); // search for notification to modify.
        if(notification == null){ // if null then returns to avoid all of the follow code.
            return null;
        }
        notification.setStatus(NotificationStatus.ACCEPTED);
        repo.save(notification);
        NotificationModel confirmed = new NotificationModel();
        confirmed.setSender(notification.getReceiver());
        confirmed.setReceiver(notification.getSender());
        confirmed.setVehicle(notification.getVehicle());
        confirmed.setContent("Your booking request was approved!");
        confirmed.setStatus(NotificationStatus.ACCEPTED);
        repo.save(confirmed);
        return notification;
    }
    public List<NotificationModel> getNotifications(Long CurrentUserId){
        return repo.findByReceiverUserId(CurrentUserId);
    }

    public void checkPricetarget(VehicleModel vehicle){
        List<WatchModel> watchers = watchRepo.findByVehicleId(vehicle.getVehicleId());
        for(WatchModel watch : watchers){
            if(watch.getTargetPrice()!= null && vehicle.getPrice()<= watch.getTargetPrice()){
                NotificationModel notify = new NotificationModel();
                notify.setSender(userRepo.findById(vehicle.getOwnerId()).orElse(null));
                notify.setReceiver(userRepo.findById(watch.getUserId()).orElse(null));
                 notify.setContent(vehicle.getMake() + " "+ vehicle.getModel() + " ( vehicleID: " +vehicle.getVehicleId()+" ) has lowered its price!" );
                 repo.save(notify);
            }
        }
    }
    public void vehicleBecameAvailable(VehicleModel vehicle){
        List<WatchModel> watchers = watchRepo.findByVehicleId(vehicle.getVehicleId());
        for(WatchModel watch : watchers){
            if (Boolean.TRUE.equals(watch.getWatchAvailability())){
                NotificationModel notify = new NotificationModel();
                notify.setSender(userRepo.findById(vehicle.getOwnerId()).orElse(null));
                notify.setReceiver(userRepo.findById(watch.getUserId()).orElse(null));
                notify.setContent(vehicle.getMake() + " "+ vehicle.getModel() + " ( vehicleID: " +vehicle.getVehicleId()+" ) is now available!" );
                repo.save(notify);
            }
        }
    }
    public void paymentRecieved(PaymentModel payment){
        NotificationModel notify = new NotificationModel();
        notify.setReceiver(userRepo.findById(payment.getReceiverId()).orElseThrow());
        notify.setContent("You recieved $"+ payment.getAmount());
        repo.save(notify);
    }
    public void paymentSent(PaymentModel payment){
        NotificationModel notify = new NotificationModel();
        notify.setReceiver(userRepo.findById(payment.getPayerId()).orElseThrow());
        notify.setContent("Payment of $"+ payment.getAmount()+ " completed.");
        repo.save(notify);
    }

}
