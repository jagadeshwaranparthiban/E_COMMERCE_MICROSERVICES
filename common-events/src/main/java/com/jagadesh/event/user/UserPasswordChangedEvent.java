package com.jagadesh.event.user;

import java.time.Instant;

public class UserPasswordChangedEvent {
    private final String eventId;
    private final String userId;
    private final String emailId;
    private final Instant occuredAt;

    public UserPasswordChangedEvent() {
        this.eventId = null;
        this.userId = null;
        this.emailId = null;
        this.occuredAt = null;
    }

    public UserPasswordChangedEvent(String eventId, String userId, String emailId, Instant occuredAt) {
        this.eventId = eventId;
        this.userId = userId;
        this.emailId = emailId;
        this.occuredAt = occuredAt;
    }

    public String getEventId() {
        return eventId;
    }

    public String getUserId() {
        return userId;
    }

    public String getEmailId() {
        return emailId;
    }

    public Instant getOccuredAt() {
        return occuredAt;
    }
}
