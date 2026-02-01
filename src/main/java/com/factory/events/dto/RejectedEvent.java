package com.factory.events.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * DTO for rejected event with reason.
 */
public class RejectedEvent {

    @JsonProperty("eventId")
    private String eventId;

    @JsonProperty("reason")
    private String reason;

    public RejectedEvent() {
    }

    public RejectedEvent(String eventId, String reason) {
        this.eventId = eventId;
        this.reason = reason;
    }

    public String getEventId() {
        return eventId;
    }

    public void setEventId(String eventId) {
        this.eventId = eventId;
    }

    public String getReason() {
        return reason;
    }

    public void setReason(String reason) {
        this.reason = reason;
    }
}

