package com.factory.events.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;

/**
 * Response for batch ingestion endpoint.
 */
@Schema(description = "Response for batch event ingestion")
public class BatchEventResponse {

    @Schema(description = "Number of events accepted and stored", example = "95")
    @JsonProperty("accepted")
    private int accepted;

    @Schema(description = "Number of events that were duplicates (same eventId with same payload)", example = "3")
    @JsonProperty("deduped")
    private int deduped;

    @Schema(description = "Number of events that were updated (same eventId with different payload)", example = "2")
    @JsonProperty("updated")
    private int updated;

    @Schema(description = "Number of events rejected due to validation errors", example = "0")
    @JsonProperty("rejected")
    private int rejected;

    @Schema(description = "List of rejected events with rejection reasons")
    @JsonProperty("rejectedEvents")
    private List<RejectedEvent> rejectedEvents;

    public BatchEventResponse() {
    }

    public BatchEventResponse(int accepted, int deduped, int updated, int rejected,
                              List<RejectedEvent> rejectedEvents) {
        this.accepted = accepted;
        this.deduped = deduped;
        this.updated = updated;
        this.rejected = rejected;
        this.rejectedEvents = rejectedEvents;
    }

    public int getAccepted() {
        return accepted;
    }

    public void setAccepted(int accepted) {
        this.accepted = accepted;
    }

    public int getDeduped() {
        return deduped;
    }

    public void setDeduped(int deduped) {
        this.deduped = deduped;
    }

    public int getUpdated() {
        return updated;
    }

    public void setUpdated(int updated) {
        this.updated = updated;
    }

    public int getRejected() {
        return rejected;
    }

    public void setRejected(int rejected) {
        this.rejected = rejected;
    }

    public List<RejectedEvent> getRejectedEvents() {
        return rejectedEvents;
    }

    public void setRejectedEvents(List<RejectedEvent> rejectedEvents) {
        this.rejectedEvents = rejectedEvents;
    }
}

