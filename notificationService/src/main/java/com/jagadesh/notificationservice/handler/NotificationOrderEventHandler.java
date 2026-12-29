package com.jagadesh.notificationservice.handler;

import com.jagadesh.event.order.OrderConfirmedEvent;
import com.jagadesh.notificationservice.repository.ProcessedEventRepo;
import com.jagadesh.notificationservice.service.NotificationService;
import jakarta.transaction.Transactional;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaHandler;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

@KafkaListener(
        topics = "order-event",
        groupId = "noticication-group"
)
@Service
@Slf4j
public class NotificationOrderEventHandler {

    private ProcessedEventRepo processedEventRepo;
    private NotificationService notificationService;

    public NotificationOrderEventHandler(ProcessedEventRepo processedEventRepo, NotificationService notificationService) {
        this.processedEventRepo = processedEventRepo;
        this.notificationService = notificationService;
    }

    @KafkaHandler
    @Transactional
    public void handleOrderConfirmedEvent(OrderConfirmedEvent orderConfirmedEvent) {
        if(processedEventRepo.existsById(orderConfirmedEvent.getOrderId())) {
            return;
        }
    }

    @KafkaHandler(isDefault = true)
    public void handleDefaultEvent(Object object) {
        log.warn("Received unknown event: {}", object);
    }

}
