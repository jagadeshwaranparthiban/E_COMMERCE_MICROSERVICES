package com.jagadesh.productCommandService.service;

import com.jagadesh.event.product.*;
import com.jagadesh.productCommandService.dto.ProductEvent;
import com.jagadesh.productCommandService.dto.ProductRequestDto;
import com.jagadesh.productCommandService.dto.ProductResponseDto;
import com.jagadesh.productCommandService.dto.ProductUpdateRequestDto;
import com.jagadesh.productCommandService.dto.SuccessResponse;
import com.jagadesh.productCommandService.exception.ProductAlreadyExistsException;
import com.jagadesh.productCommandService.exception.ProductDoesNotExistException;
import com.jagadesh.productCommandService.model.Product;
import com.jagadesh.productCommandService.repository.ProductRepo;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

@Service
public class ProductCommandService {

    public static final int MAX_BULK_SIZE = 10_000;
    private static final int DB_BATCH_SIZE = 500;

    private ProductRepo productRepo;
    private ProductEventPublisher productEventPublisher;

    @PersistenceContext
    private EntityManager entityManager;

    public ProductCommandService(
            ProductRepo productRepo, ProductEventPublisher productEventPublisher) {
        this.productRepo = productRepo;
        this.productEventPublisher = productEventPublisher;
    }

    public ProductResponseDto addProduct(ProductRequestDto product) {

        Optional<Product> existingProduct = productRepo.findByName(product.name());

        if (existingProduct.isPresent()) {
            throw new ProductDoesNotExistException("Product with name " + product.name() + " already exists");
        }

        Product newProduct = productRepo.save(
                new Product(
                        product.name(),
                        product.description(),
                        product.category(),
                        product.price()));

        ProductCreatedEvent productCreatedEvent = new ProductCreatedEvent(
                UUID.randomUUID().toString(),
                newProduct.getProductId(),
                newProduct.getName(),
                newProduct.getDescription(),
                newProduct.getCategory(),
                newProduct.getPrice(),
                1,
                Instant.now());
        productEventPublisher.publishProductCreatedEvent(productCreatedEvent);

        return toDto(newProduct);
    }

    /**
     * Validates and atomically persists up to 10,000 products in batched chunks,
     * publishing ProductCreatedEvent messages to Kafka after transaction commit.
     */
    @Transactional
    public SuccessResponse addProductsBulk(List<ProductRequestDto> products) {
        Set<String> uniqueNames = validateBulkRequest(products);
        ensureNamesDoNotExist(new ArrayList<>(uniqueNames));

        List<ProductCreatedEvent> eventsToPublish = saveInChunks(products);
        publishAfterCommit(eventsToPublish);

        String unit = eventsToPublish.size() == 1 ? "product" : "products";
        return new SuccessResponse("Successfully added " + eventsToPublish.size() + " " + unit);
    }

    private Set<String> validateBulkRequest(List<ProductRequestDto> products) {
        if (products == null || products.isEmpty()) {
            throw new IllegalArgumentException("Product list must not be empty");
        }
        if (products.size() > MAX_BULK_SIZE) {
            throw new IllegalArgumentException(
                    "Cannot add more than " + MAX_BULK_SIZE + " products in a single request");
        }

        Set<String> uniqueNames = new LinkedHashSet<>(products.size());
        for (int i = 0; i < products.size(); i++) {
            ProductRequestDto dto = products.get(i);
            if (dto == null) {
                throw new IllegalArgumentException("Product at index " + i + " must not be null");
            }
            if (dto.name() == null || dto.name().isBlank()) {
                throw new IllegalArgumentException("Product name must not be blank at index " + i);
            }
            if (dto.category() == null) {
                throw new IllegalArgumentException("Product category must not be null at index " + i);
            }
            if (dto.price() == null || dto.price().compareTo(BigDecimal.ZERO) < 0) {
                throw new IllegalArgumentException("Product price must be non-null and non-negative at index " + i);
            }
            if (!uniqueNames.add(dto.name())) {
                throw new ProductAlreadyExistsException("Duplicate product name in request: " + dto.name());
            }
        }
        return uniqueNames;
    }

    private void ensureNamesDoNotExist(List<String> names) {
        for (int start = 0; start < names.size(); start += DB_BATCH_SIZE) {
            int end = Math.min(start + DB_BATCH_SIZE, names.size());
            Set<String> existingNames = productRepo.findExistingNames(names.subList(start, end));
            if (existingNames != null && !existingNames.isEmpty()) {
                String sample = existingNames.stream().limit(10).reduce((a, b) -> a + ", " + b).orElse("");
                String suffix = existingNames.size() > 10 ? " (and " + (existingNames.size() - 10) + " more)" : "";
                throw new ProductAlreadyExistsException("Products already exist with names: " + sample + suffix);
            }
        }
    }

    private List<ProductCreatedEvent> saveInChunks(List<ProductRequestDto> products) {
        List<ProductCreatedEvent> events = new ArrayList<>(products.size());
        Instant occurredAt = Instant.now();

        for (int start = 0; start < products.size(); start += DB_BATCH_SIZE) {
            int end = Math.min(start + DB_BATCH_SIZE, products.size());
            List<Product> batch = new ArrayList<>(end - start);
            for (int i = start; i < end; i++) {
                ProductRequestDto dto = products.get(i);
                batch.add(new Product(dto.name(), dto.description(), dto.category(), dto.price()));
            }

            List<Product> savedBatch = productRepo.saveAll(batch);
            if (entityManager != null) {
                // Flush and clear per chunk so Hibernate executes JDBC batches without
                // retaining 10k entities in memory.
                entityManager.flush();
                entityManager.clear();
            }

            for (Product saved : savedBatch) {
                events.add(new ProductCreatedEvent(
                        UUID.randomUUID().toString(),
                        saved.getProductId(),
                        saved.getName(),
                        saved.getDescription(),
                        saved.getCategory(),
                        saved.getPrice(),
                        1,
                        occurredAt));
            }
        }
        return events;
    }

    private void publishAfterCommit(List<ProductCreatedEvent> events) {
        if (TransactionSynchronizationManager.isSynchronizationActive()) {
            TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
                @Override
                public void afterCommit() {
                    productEventPublisher.publishProductCreatedEvents(events);
                }
            });
        } else {
            productEventPublisher.publishProductCreatedEvents(events);
        }
    }

    public ProductResponseDto updateProduct(long id, ProductUpdateRequestDto updatedProduct) {
        Optional<Product> product = productRepo.findById(id);

        if (product.isEmpty()) {
            throw new ProductDoesNotExistException("product: " + id + " not found");
        }

        Product existingProduct = product.get();

        boolean isNameChanged = !updatedProduct.name().equals(existingProduct.getName());
        boolean isPriceChanged = !updatedProduct.price().equals(existingProduct.getPrice());
        boolean isDescriptionChanged = !updatedProduct.description().equals(existingProduct.getDescription());
        boolean isCategoryChanged = !updatedProduct.category().equals(existingProduct.getCategory());

        Product newlyUpdatedProduct;

        if (isNameChanged) {
            ProductNameChangedEvent productNameChangedEvent = new ProductNameChangedEvent(
                    UUID.randomUUID().toString(),
                    id,
                    existingProduct.getName(),
                    updatedProduct.name(),
                    1,
                    Instant.now());

            existingProduct.setName(updatedProduct.name());
            newlyUpdatedProduct = productRepo.save(existingProduct);
            productEventPublisher.publishProductNameChangedEvent(productNameChangedEvent);
        }

        if (isPriceChanged) {
            ProductPriceChangedEvent productPriceChangedEvent = new ProductPriceChangedEvent(
                    UUID.randomUUID().toString(),
                    id,
                    existingProduct.getPrice(),
                    updatedProduct.price(),
                    1,
                    Instant.now());

            existingProduct.setPrice(updatedProduct.price());
            newlyUpdatedProduct = productRepo.save(existingProduct);
            productEventPublisher.publishProductPriceChangedEvent(productPriceChangedEvent);
        }

        if (isDescriptionChanged) {
            ProductDescriptionChangedEvent productDescriptionChangedEvent = new ProductDescriptionChangedEvent(
                    UUID.randomUUID().toString(),
                    id,
                    existingProduct.getDescription(),
                    updatedProduct.description(),
                    1,
                    Instant.now());

            existingProduct.setDescription(updatedProduct.description());
            newlyUpdatedProduct = productRepo.save(existingProduct);
            productEventPublisher.publishProductDescriptionChangedEvent(productDescriptionChangedEvent);
        }

        if (isCategoryChanged) {
            ProductCategoryChangedEvent productCategoryChangedEvent = new ProductCategoryChangedEvent(
                    UUID.randomUUID().toString(),
                    id,
                    existingProduct.getCategory(),
                    updatedProduct.category(),
                    1,
                    Instant.now());

            existingProduct.setCategory(updatedProduct.category());
            newlyUpdatedProduct = productRepo.save(existingProduct);
            productEventPublisher.publishProductCategoryChangedEvent(productCategoryChangedEvent);
        } else {
            newlyUpdatedProduct = existingProduct;
        }

        return toDto(newlyUpdatedProduct);
    }

    public String deleteProduct(String productName) {
        Optional<Product> existingProduct = productRepo.findByName(productName);

        if (existingProduct.isEmpty()) {
            throw new ProductDoesNotExistException("product: " + productName + " not found");
        }
        Product product = existingProduct.get();
        productRepo.delete(product);

        ProductDiscontinuedEvent productDiscontinuedEvent = new ProductDiscontinuedEvent(
                UUID.randomUUID().toString(),
                product.getProductId(),
                1,
                Instant.now());
        productEventPublisher.publishProductDiscontinuedEvent(productDiscontinuedEvent);

        return "product: " + productName + " deleted successfully";
    }

    private ProductResponseDto toDto(Product product) {
        return new ProductResponseDto(
                product.getProductId(),
                product.getName(),
                product.getDescription(),
                product.getCategory(),
                product.getPrice());
    }
}
