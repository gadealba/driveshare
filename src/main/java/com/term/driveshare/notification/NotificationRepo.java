package com.term.driveshare.notification;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
public interface NotificationRepo extends JpaRepository<NotificationModel,Long> {
    List<NotificationModel>
        findByReceiverUserId(Long userId);

    List<NotificationModel>
        findBySenderUserId(Long userId);

    List<NotificationModel>
        findByReceiverUserIdAndStatus(
            Long userId,
            NotificationStatus status);
}
