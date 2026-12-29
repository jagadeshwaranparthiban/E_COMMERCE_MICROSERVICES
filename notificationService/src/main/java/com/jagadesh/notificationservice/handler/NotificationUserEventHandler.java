package com.jagadesh.notificationservice.handler;

import com.jagadesh.event.user.UserCreatedEvent;
import com.jagadesh.event.user.UserPasswordChangedEvent;
import com.jagadesh.event.user.UserPasswordResetRequestedEvent;
import com.jagadesh.notificationservice.model.ProcessedEvent;
import com.jagadesh.notificationservice.repository.ProcessedEventRepo;
import com.jagadesh.notificationservice.service.NotificationService;
import jakarta.transaction.Transactional;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaHandler;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

@KafkaListener(
        topics = "user-event",
        groupId = "notification-group"
)
@Service
@Slf4j
public class NotificationUserEventHandler {
    private NotificationService notificationService;
    private ProcessedEventRepo processedEventRepo;

    public NotificationUserEventHandler(NotificationService notificationService, ProcessedEventRepo processedEventRepo) {
        this.notificationService = notificationService;
        this.processedEventRepo = processedEventRepo;
    }

    @KafkaHandler
    @Transactional
    public void handleUserCreatedEvent(UserCreatedEvent userCreatedEvent) {
        if(processedEventRepo.existsById(userCreatedEvent.getEventId())) {
            return;
        }
        notificationService.sendWelcomeNotification(
                userCreatedEvent.getEmailId(),
                userCreatedEvent.getUserName()
        );

        processedEventRepo.save(
                new ProcessedEvent(
                        userCreatedEvent.getEventId()
                )
        );
        log.info("EventId={} UserId={} action=USER_CREATED_NOTIFICATION_SENT status=SUCCESS",
                userCreatedEvent.getEventId(),
                userCreatedEvent.getUserId()
        );
    }

    @KafkaHandler
    @Transactional
    public void handleUSerPasswordResetRequestedEvent(UserPasswordResetRequestedEvent userPasswordResetRequestedEvent) {
        if(processedEventRepo.existsById(userPasswordResetRequestedEvent.getEventId())) {
            return;
        }

        String resetLink = "http://localhost:5173/reset-password?token=" + userPasswordResetRequestedEvent.getTokenHash();
        notificationService.sendPasswordResetNotification(
                userPasswordResetRequestedEvent.getEmailId(),
                resetLink
        );
        processedEventRepo.save(
                new ProcessedEvent(
                        userPasswordResetRequestedEvent.getEventId()
                )
        );
        log.info("EventId={} UserId={} action=PASSWORD_RESET_NOTIFICATION_SENT status=SUCCESS",
                userPasswordResetRequestedEvent.getEventId(),
                userPasswordResetRequestedEvent.getUserId()
        );

    }

    @KafkaHandler
    @Transactional
    public void handleUserPasswordChangedEvent(UserPasswordChangedEvent userPasswordChangedEvent) {
        if(processedEventRepo.existsById(userPasswordChangedEvent.getEventId())) {
            return;
        }

        notificationService.sendPasswordChangeNotification(
                userPasswordChangedEvent.getEmailId()
        );
        processedEventRepo.save(
                new ProcessedEvent(
                        userPasswordChangedEvent.getEventId()
                )
        );
        log.info("EventId={} UserId={} action=PASSWORD_CHANGE_NOTIFICATION_SENT status=SUCCESS",
                userPasswordChangedEvent.getEventId(),
                userPasswordChangedEvent.getUserId()
        );
    }
    @KafkaHandler(isDefault = true)
    public void handleDefaultEvent(Object object) {
        log.warn("Received unknown event: {}", object);
    }
}
