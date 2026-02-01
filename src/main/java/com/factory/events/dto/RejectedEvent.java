package com.factory.events.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.v3.oas.annotations.media.Schema;

/**
 * DTO for rejected event with reason.
 */
@Schema(description = "Rejected event with rejection reason")
public class RejectedEvent {

    @Schema(description = "Event identifier that was rejected", example = "EVT-2024-001")
    @JsonProperty("eventId")
    private String eventId;

    @Schema(description = "Reason for rejection", example = "durationMs must be >= 0")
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

