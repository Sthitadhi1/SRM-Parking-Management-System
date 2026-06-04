package com.srm.parking.smart.repository;

import com.srm.parking.smart.entity.SmartNotification;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SmartNotificationRepository extends JpaRepository<SmartNotification, Long> {
    List<SmartNotification> findTop25ByRecipientOrderByCreatedAtDesc(String recipient);
}
