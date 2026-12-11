package com.jagadesh.productCommandService.service;

import java.util.List;

import com.jagadesh.event.product.*;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

@Service
@Slf4j
public class ProductEventPublisher {

    private KafkaTemplate<String, Object> kafkaTemplate;

    public ProductEventPublisher(KafkaTemplate<String, Object> kafkaTemplate) {
        this.kafkaTemplate = kafkaTemplate;
    }

    private void logEventPublished(Object event, Long productId, String eventId) {
        log.info(
                "eventId={} productId={} eventType={} action=PUBLISHED",
                eventId,
                productId,
                event.getClass().getSimpleName()
        );
    }

    public void publishProductCreatedEvent(ProductCreatedEvent productCreatedEvent) {
        kafkaTemplate.send(
                "product-event",
                String.valueOf(productCreatedEvent.getProductId()),
                productCreatedEvent
        );
        logEventPublished(productCreatedEvent, productCreatedEvent.getProductId(), productCreatedEvent.getClass().getSimpleName());
    }

    /**
     * Publishes a batch of ProductCreatedEvent messages to Kafka asynchronously and logs a single summary entry.
     */
    public void publishProductCreatedEvents(List<ProductCreatedEvent> events) {
        if (events == null || events.isEmpty()) {
            return;
        }
        for (ProductCreatedEvent event : events) {
            kafkaTemplate.send(
                    "product-event",
                    String.valueOf(event.getProductId()),
                    event
            ).whenComplete((result, ex) -> {
                if (ex != null) {
                    log.error(
                            "eventId={} productId={} eventType=ProductCreatedEvent action=PUBLISH_FAILED error={}",
                            event.getEventId(),
                            event.getProductId(),
                            ex.getMessage(),
                            ex
                    );
                }
            });
        }
        log.info("action=BULK_PUBLISHED eventType=ProductCreatedEvent count={}", events.size());
    }

    public void publishProductPriceChangedEvent(ProductPriceChangedEvent productPriceChangedEvent) {
        kafkaTemplate.send(
                "product-event",
                String.valueOf(productPriceChangedEvent.getProductId()),
                productPriceChangedEvent
        );
        logEventPublished(productPriceChangedEvent, productPriceChangedEvent.getProductId(), productPriceChangedEvent.getClass().getSimpleName());
    }

    public void publishProductNameChangedEvent(ProductNameChangedEvent productNameChangedEvent) {
        kafkaTemplate.send(
                "product-event",
                String.valueOf(productNameChangedEvent.getProductId()),
                productNameChangedEvent
        );
        logEventPublished(productNameChangedEvent, productNameChangedEvent.getProductId(), productNameChangedEvent.getClass().getSimpleName());
    }

    public void publishProductDescriptionChangedEvent(ProductDescriptionChangedEvent productDescriptionChangedEvent) {
        kafkaTemplate.send(
                "product-event",
                String.valueOf(productDescriptionChangedEvent.getProductId()),
                productDescriptionChangedEvent
        );
        logEventPublished(productDescriptionChangedEvent, productDescriptionChangedEvent.getProductId(), productDescriptionChangedEvent.getClass().getSimpleName());
    }

    public void publishProductCategoryChangedEvent(ProductCategoryChangedEvent productCategoryChangedEvent) {
        kafkaTemplate.send(
                "product-event",
                String.valueOf(productCategoryChangedEvent.getProductId()),
                productCategoryChangedEvent
        );
        logEventPublished(productCategoryChangedEvent, productCategoryChangedEvent.getProductId(), productCategoryChangedEvent.getClass().getSimpleName());
    }
    public void publishProductDiscontinuedEvent(ProductDiscontinuedEvent productDiscontinuedEvent) {
        kafkaTemplate.send(
                "product-event",
                String.valueOf(productDiscontinuedEvent.getProductId()),
                productDiscontinuedEvent
        );
        logEventPublished(productDiscontinuedEvent, productDiscontinuedEvent.getProductId(), productDiscontinuedEvent.getClass().getSimpleName());
    }
}
