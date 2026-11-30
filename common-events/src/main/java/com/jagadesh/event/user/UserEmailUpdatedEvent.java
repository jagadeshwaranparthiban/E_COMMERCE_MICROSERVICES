package com.jagadesh.event.user;

import java.time.Instant;

public class UserEmailUpdatedEvent {
    private final String eventId;
    private final String userId;
    private final String newEmail;
    private final Instant occuredAt;

    public UserEmailUpdatedEvent() {
        this.eventId = null;
        this.userId = null;
        this.newEmail = null;
        this.occuredAt = null;
    }

    public UserEmailUpdatedEvent(String eventId, String userId, String newEmail, Instant occuredAt) {
        this.eventId = eventId;
        this.userId = userId;
        this.newEmail = newEmail;
        this.occuredAt = occuredAt;
    }

    public String getEventId() {
        return eventId;
    }

    public String getUserId() {
        return userId;
    }

    public String getNewEmail() {
        return newEmail;
    }

    public Instant getOccuredAt() {
        return occuredAt;
    }
}
