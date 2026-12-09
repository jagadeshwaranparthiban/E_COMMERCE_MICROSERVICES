package com.jagadesh.event.product;

import java.time.Instant;

public class ProductCategoryChangedEvent {
    private final String eventId;
    private final long productId;
    private final ProductCategory oldCategory;
    private final ProductCategory newCategory;
    private final int version;
    private final Instant occuredAt;

    public ProductCategoryChangedEvent() {
        this.eventId = null;
        this.productId = 0;
        this.oldCategory = null;
        this.newCategory = null;
        this.version = 0;
        this.occuredAt = null;
    }

    public ProductCategoryChangedEvent(
            String eventId,
            long productId,
            ProductCategory oldCategory,
            ProductCategory newCategory,
            int version,
            Instant occuredAt) {
        this.eventId = eventId;
        this.productId = productId;
        this.oldCategory = oldCategory;
        this.newCategory = newCategory;
        this.version = version;
        this.occuredAt = occuredAt;
    }

    public String getEventId() {
        return eventId;
    }

    public long getProductId() {
        return productId;
    }

    public ProductCategory getOldCategory() {
        return oldCategory;
    }

    public ProductCategory getNewCategory() {
        return newCategory;
    }

    public int getVersion() {
        return version;
    }

    public Instant getOccuredAt() {
        return occuredAt;
    }
}
