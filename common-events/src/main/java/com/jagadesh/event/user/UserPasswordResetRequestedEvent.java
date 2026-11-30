package com.jagadesh.event.user;

import java.time.Instant;

public class UserPasswordResetRequestedEvent {
    private final String eventId;
    private final String userId;
    private final String tokenHash;
    private final String emailId;
    private final Instant expiresAt;
    private final Instant occuredAt;

    public UserPasswordResetRequestedEvent() {
        this.eventId = null;
        this.userId = null;
        this.tokenHash = null;
        this.emailId = null;
        this.expiresAt = null;
        this.occuredAt = null;
    }

    public UserPasswordResetRequestedEvent(String eventId, String userId, String tokenHash, String emailId, Instant expiresAt, Instant occuredAt) {
        this.eventId = eventId;
        this.userId = userId;
        this.tokenHash = tokenHash;
        this.emailId = emailId;
        this.expiresAt = expiresAt;
        this.occuredAt = occuredAt;
    }

    public String getEventId() {
        return eventId;
    }

    public String getUserId() {
        return userId;
    }

    public String getTokenHash() {
        return tokenHash;
    }

    public String getEmailId() {
        return emailId;
    }

    public Instant getExpiresAt() {
        return expiresAt;
    }

    public Instant getOccuredAt() {
        return occuredAt;
    }
}
