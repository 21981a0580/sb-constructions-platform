package com.sbconstructions.service;

import com.sbconstructions.entity.ActivityLog;
import com.sbconstructions.entity.Notification;
import com.sbconstructions.entity.User;
import com.sbconstructions.repository.ActivityLogRepository;
import com.sbconstructions.repository.NotificationRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

@Service
public class AuditNotificationService {

    private static final Logger log = LoggerFactory.getLogger(AuditNotificationService.class);

    private final ActivityLogRepository activityLogRepository;
    private final NotificationRepository notificationRepository;

    public AuditNotificationService(ActivityLogRepository activityLogRepository,
                                    NotificationRepository notificationRepository) {
        this.activityLogRepository = activityLogRepository;
        this.notificationRepository = notificationRepository;
    }

    public void logActivity(String actorEmail, String action, String entityType, String entityId, String details) {
        activityLogRepository.save(new ActivityLog(actorEmail, action, entityType, entityId, details));
    }

    public void notifyUser(User user, String title, String message, String category) {
        if (user == null) return;
        Notification n = new Notification();
        n.setUser(user);
        n.setTitle(title);
        n.setMessage(message);
        n.setCategory(category);
        notificationRepository.save(n);
        log.info("Notification dispatched [{}] to {}: {}", category, user.getEmail(), title);
    }
}
