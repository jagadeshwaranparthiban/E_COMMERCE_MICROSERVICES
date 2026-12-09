package com.jagadesh.productQueryService.service;

import com.jagadesh.event.product.*;
import com.jagadesh.productQueryService.exception.NonRetryableEventException;
import com.jagadesh.productQueryService.model.ProcessedEvent;
import com.jagadesh.productQueryService.model.Product;
import com.jagadesh.productQueryService.repository.ProcessedEventRepo;
import com.jagadesh.productQueryService.repository.ProductRepo;
import jakarta.transaction.Transactional;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaHandler;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;


@KafkaListener(
        topics = "product-event",
        groupId = "product-group"
)
@Service
@Slf4j
public class ProductEventHandler {

    private ProductRepo productRepo;
    private ProcessedEventRepo processedEventRepo;

    public ProductEventHandler(ProductRepo productRepo, ProcessedEventRepo processedEventRepo) {
        this.productRepo = productRepo;
        this.processedEventRepo = processedEventRepo;
    }

    private void logEventPublished(Object event, Long productId, String eventId) {
        log.info(
                "eventId={} productId={} eventType={} action=PUBLISHED",
                eventId,
                productId,
                event.getClass().getSimpleName()
        );
    }

    @KafkaHandler
    @Transactional
    public void processProductCreatedEvent(ProductCreatedEvent productCreatedEvent) {

        if(processedEventRepo.existsById(productCreatedEvent.getEventId())) {
            return;
        }

        Product newProduct = new Product(
                productCreatedEvent.getProductId(),
                productCreatedEvent.getName(),
                productCreatedEvent.getDescription(),
                productCreatedEvent.getCategory(),
                productCreatedEvent.getPrice()
        );

        productRepo.save(newProduct);
        processedEventRepo.save(new ProcessedEvent(productCreatedEvent.getEventId()));

        logEventPublished(productCreatedEvent.getEventId(), productCreatedEvent.getProductId(), productCreatedEvent.getEventId());
    }

    @KafkaHandler
    @Transactional
    public void processProductPriceChangedEvent(ProductPriceChangedEvent productPriceChangedEvent) {

        if(processedEventRepo.existsById(productPriceChangedEvent.getEventId())) {
            return;
        }

        Product product = productRepo.findById(productPriceChangedEvent.getProductId())
                .orElseThrow(()-> new NonRetryableEventException(
                        "Product not found for the event "+productPriceChangedEvent.getEventId()
                ));

        product.setPrice(productPriceChangedEvent.getNewPrice());

        productRepo.save(product);
        processedEventRepo.save(new ProcessedEvent(productPriceChangedEvent.getEventId()));

        logEventPublished(productPriceChangedEvent.getEventId(), productPriceChangedEvent.getProductId(), productPriceChangedEvent.getEventId());
    }

    @KafkaHandler
    @Transactional
    public void processProductDiscontinuedEvent(ProductDiscontinuedEvent productDiscontinuedEvent) {

        if(processedEventRepo.existsById(productDiscontinuedEvent.getEventId())) {
            return;
        }

        Product product = productRepo.findById(productDiscontinuedEvent.getProductId())
                .orElseThrow(()-> new NonRetryableEventException(
                        "Product not found for the event "+productDiscontinuedEvent.getEventId()
                ));

        productRepo.delete(product);
        processedEventRepo.save(new ProcessedEvent(productDiscontinuedEvent.getEventId()));

        logEventPublished(productDiscontinuedEvent.getEventId(), productDiscontinuedEvent.getProductId(), productDiscontinuedEvent.getEventId());
    }

    @KafkaHandler
    @Transactional
    public void processProductNameChangedEvent(ProductNameChangedEvent productNameChangedEvent) {

        if(processedEventRepo.existsById(productNameChangedEvent.getEventId())) {
            return;
        }

        Product product = productRepo.findById(productNameChangedEvent.getProductId())
                .orElseThrow(()-> new NonRetryableEventException(
                        "Product not found for the event "+productNameChangedEvent.getEventId()
                ));

        product.setName(productNameChangedEvent.getNewName());

        productRepo.save(product);
        processedEventRepo.save(new ProcessedEvent(productNameChangedEvent.getEventId()));

        logEventPublished(productNameChangedEvent.getEventId(), productNameChangedEvent.getProductId(), productNameChangedEvent.getEventId());
    }

    @KafkaHandler
    @Transactional
    public void handleProductDescriptionChangedEvent(ProductDescriptionChangedEvent productDescriptionChangedEvent) {

        if(processedEventRepo.existsById(productDescriptionChangedEvent.getEventId())) {
            return;
        }

        Product product = productRepo.findById(productDescriptionChangedEvent.getProductId())
                .orElseThrow(()-> new NonRetryableEventException(
                        "Product not found for the event "+productDescriptionChangedEvent.getEventId()
                ));

        product.setDescription(productDescriptionChangedEvent.getNewDescription());
        productRepo.save(product);
        processedEventRepo.save(new ProcessedEvent(productDescriptionChangedEvent.getEventId()));

        logEventPublished(productDescriptionChangedEvent.getEventId(), productDescriptionChangedEvent.getProductId(), productDescriptionChangedEvent.getEventId());
    }

    @KafkaHandler
    @Transactional
    public void handleProductCategoryChangedEvent(ProductCategoryChangedEvent productCategoryChangedEvent) {

        if(processedEventRepo.existsById(productCategoryChangedEvent.getEventId())) {
            return;
        }

        Product product = productRepo.findById(productCategoryChangedEvent.getProductId())
                .orElseThrow(()-> new NonRetryableEventException(
                        "Product not found for the event "+productCategoryChangedEvent.getEventId()
                ));

        product.setCategory(productCategoryChangedEvent.getNewCategory());
        productRepo.save(product);
        processedEventRepo.save(new ProcessedEvent(productCategoryChangedEvent.getEventId()));

        logEventPublished(productCategoryChangedEvent.getEventId(), productCategoryChangedEvent.getProductId(), productCategoryChangedEvent.getEventId());
    }

    @KafkaHandler(isDefault = true)
    public void handleUnknown(Object event) {
        log.warn(
                "action=UNKNOWN_EVENT_RECEIVED payloadType={} payload={}",
                event.getClass().getName(),
                event
        );
    }
}
