package com.jagadesh.productCommandService.service;

import com.jagadesh.event.product.ProductCategory;
import com.jagadesh.event.product.ProductCreatedEvent;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.kafka.core.KafkaTemplate;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.CompletableFuture;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ProductEventPublisherTest {

    @Mock
    private KafkaTemplate<String, Object> kafkaTemplate;

    @InjectMocks
    private ProductEventPublisher productEventPublisher;

    @Test
    void publishProductCreatedEvents_sendsAllEventsToTopic() {
        when(kafkaTemplate.send(anyString(), anyString(), any()))
                .thenReturn(CompletableFuture.completedFuture(null));

        List<ProductCreatedEvent> events = List.of(
                new ProductCreatedEvent("e1", 101L, "P1", "D1", ProductCategory.BOOKS, BigDecimal.ONE, 1, Instant.now()),
                new ProductCreatedEvent("e2", 102L, "P2", "D2", ProductCategory.TOYS, BigDecimal.TEN, 1, Instant.now())
        );

        productEventPublisher.publishProductCreatedEvents(events);

        verify(kafkaTemplate).send("product-event", "101", events.get(0));
        verify(kafkaTemplate).send("product-event", "102", events.get(1));
        verifyNoMoreInteractions(kafkaTemplate);
    }

    @Test
    void publishProductCreatedEvents_ignoresEmptyOrNullList() {
        productEventPublisher.publishProductCreatedEvents(null);
        productEventPublisher.publishProductCreatedEvents(Collections.emptyList());

        verifyNoInteractions(kafkaTemplate);
    }
}
