package com.hospital.notificationops.repository;

import com.hospital.notificationops.model.NotificationAlert;
import com.hospital.notificationops.model.NotificationStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface NotificationAlertRepository extends JpaRepository<NotificationAlert, Long> {

    List<NotificationAlert> findAllByOrderByCreatedAtDesc();

    List<NotificationAlert> findByStatusOrderByCreatedAtDesc(NotificationStatus status);

    List<NotificationAlert> findByBedIdAndTypeIgnoreCaseAndStatusNot(String bedId, String type, NotificationStatus status);
}
