package com.jagadesh.event.user;

import java.time.Instant;

public class UserStatusChangedEvent {
    private final String eventId;
    private final String userId;
    private final UserAccountStatus status;
    private final Instant occuredAt;

    public UserStatusChangedEvent() {
        this.eventId = null;
        this.userId = null;
        this.status = null;
        this.occuredAt = null;
    }

    public UserStatusChangedEvent(String eventId, String userId, UserAccountStatus status, Instant occuredAt) {
        this.eventId = eventId;
        this.userId = userId;
        this.status = status;
        this.occuredAt = occuredAt;
    }

    public String getEventId() {
        return eventId;
    }

    public String getUserId() {
        return userId;
    }

    public UserAccountStatus getStatus() {
        return status;
    }

    public Instant getOccuredAt() {
        return occuredAt;
    }
}
