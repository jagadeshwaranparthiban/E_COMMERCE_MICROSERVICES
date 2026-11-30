package com.jagadesh.event.user;

import java.time.Instant;

public class UserCreatedEvent {
    private final String eventId;
    private final String userId;
    private final String userName;
    private final String emailId;
    private final Instant occuredAt;

    public UserCreatedEvent() {
        this.eventId = null;
        this.userId = null;
        this.userName = null;
        this.emailId = null;
        this.occuredAt = null;
    }

    public UserCreatedEvent(String eventId, String userId, String userName, String emailId, Instant occuredAt) {
        this.eventId = eventId;
        this.userId = userId;
        this.userName = userName;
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

    public String getUserName() {
        return userName;
    }

    public Instant getOccuredAt() {
        return occuredAt;
    }
}
