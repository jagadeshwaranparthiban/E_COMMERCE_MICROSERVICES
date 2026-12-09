package com.jagadesh.event.product;

import java.time.Instant;

public class ProductDescriptionChangedEvent {
    private final String eventId;
    private final long productId;
    private final String oldDescription;
    private final String newDescription;
    private final int version;
    private final Instant occuredAt;

    public ProductDescriptionChangedEvent() {
        this.eventId = null;
        this.productId = 0;
        this.oldDescription = null;
        this.newDescription = null;
        this.version = 0;
        this.occuredAt = null;
    }

    public ProductDescriptionChangedEvent(
            String eventId,
            long productId,
            String oldDescription,
            String newDescription,
            int version,
            Instant occuredAt) {
        this.eventId = eventId;
        this.productId = productId;
        this.oldDescription = oldDescription;
        this.newDescription = newDescription;
        this.version = version;
        this.occuredAt = occuredAt;
    }

    public String getEventId() {
        return eventId;
    }

    public long getProductId() {
        return productId;
    }

    public String getOldDescription() {
        return oldDescription;
    }

    public String getNewDescription() {
        return newDescription;
    }

    public int getVersion() {
        return version;
    }

    public Instant getOccuredAt() {
        return occuredAt;
    }
}
