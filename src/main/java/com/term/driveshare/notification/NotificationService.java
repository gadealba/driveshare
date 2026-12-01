package com.term.driveshare.notification;

import org.springframework.stereotype.Service;

import com.term.driveshare.booking.BookingModel;
import com.term.driveshare.booking.BookingRepo;
import com.term.driveshare.booking.BookingStatus;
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
    private BookingRepo bookingRepo;

    public NotificationService(NotificationRepo repo,UserRepo userRepo,VehicleRepo vehicleRepo,WatchRepo watchRepo,BookingRepo bookingRepo){
        this.repo = repo;
        this.userRepo = userRepo;
        this.vehicleRepo = vehicleRepo;
        this.watchRepo = watchRepo;
        this.bookingRepo = bookingRepo;
    }

    public NotificationModel requestVehicle(Long vehicleId){
        Long senderId = CurrentUserModel.getInstance().getUserId();
        if(senderId == null){
            return null;
        }
        UserModel sender = userRepo.findById(senderId).orElse(null);
        VehicleModel vehicle = vehicleRepo.findById(vehicleId).orElse(null);

        if(vehicle == null){
            System.out.println("\n\n\n\n\nI AM NULL\n\n\n\n\n");
            return null;
        }
        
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
        //gets booking via the notify repository and using that notify to find the vehicle which allows the booking to be found by the vehicleId.
        VehicleModel vehicle = notification.getVehicle();
        if(vehicle == null){
            throw new IllegalStateException("could not find Vehicle.");
        }

        BookingModel booking = bookingRepo.findByVehicleVehicleId(vehicle.getVehicleId()).orElse(null);
        if(booking == null){
            throw new IllegalStateException("could not find booking accociated with the notification.");
        }
        booking.setStatus(BookingStatus.ACCEPTED);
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
    public NotificationModel rejectRequest(Long notificationId){
        NotificationModel notification = repo.findById(notificationId).orElse(null); // search for notification to modify.
        if(notification == null){ // if null then returns to avoid all of the follow code.
            return null;
        }
        //trying to find the vehicle to update the booking.
        VehicleModel vehicle = repo.findById(notificationId).orElse(null).getVehicle();
        if(vehicle == null){
            throw new IllegalStateException("cannot find the vehicle");
        }
        //since its rejected, the car is now available again.
        vehicle.setIsAvailable(Boolean.TRUE);
        vehicleRepo.save(vehicle);

        //looks for vehicle in booking repo and retrieves the bookingModel.
        BookingModel bookingToDelete = bookingRepo.findByVehicleVehicleId(vehicle.getVehicleId()).orElse(null);
        if(bookingToDelete == null){
            throw new IllegalStateException("cannot find proper booking for vehicle found. ");
        }
        //successfully found so now its going to be delete in the database. 
        bookingRepo.delete(bookingToDelete);
        
        notification.setStatus(NotificationStatus.REJECTED);
        repo.save(notification);

        NotificationModel rejected = new NotificationModel();
        rejected.setSender(notification.getReceiver());
        rejected.setReceiver(notification.getSender());
        rejected.setVehicle(notification.getVehicle());
        rejected.setContent("Your booking request was reject.");
        rejected.setStatus(NotificationStatus.REJECTED);
        repo.save(rejected);

        return notification;

    }

    public List<NotificationModel> getNotifications(Long CurrentUserId){
        return repo.findByReceiverUserId(CurrentUserId);
    }

    public String deleteNotification(Long userId,Long notificationId){
        UserModel user = userRepo.findById(userId).orElse(null);
        if(user == null){
            return "User not found";
        }
        NotificationModel notify = repo.findById(notificationId).orElse(null);
        if(notify == null){
            return "no such notification found in database.";
        }

        repo.delete(notify);
        return "successfully deleted notificationId:" + notificationId;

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

    public void vehicleBooked(UserModel renter,Long vehicleId){
        NotificationModel notify = new NotificationModel();

        //finds owner of vehicle getting rented.
        Long ownerId = vehicleRepo.findById(vehicleId).orElseThrow().getOwnerId();
        UserModel owner = userRepo.findById(ownerId).orElseThrow();
        notify.setReceiver(owner);
        //sents renter of the vehicle in the notification.
        notify.setSender(renter);
        //sets vehicle in question that regards the vehiclebooking.
        VehicleModel vehicle = vehicleRepo.findById(vehicleId).orElseThrow();
        notify.setVehicle(vehicle);
        notify.setContent(renter.getUsername() + "has requested to book your "+ vehicle.getYear() + " "+ vehicle.getMake() +  " "+ vehicle.getModel()+".");
        //new notification so it is now pending.

        notify.setStatus(NotificationStatus.PENDING);
        repo.save(notify);

    }

}
