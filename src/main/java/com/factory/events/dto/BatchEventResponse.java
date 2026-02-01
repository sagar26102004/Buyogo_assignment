package com.factory.events.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.List;

/**
 * Response for batch ingestion endpoint.
 */
public class BatchEventResponse {

    @JsonProperty("accepted")
    private int accepted;

    @JsonProperty("deduped")
    private int deduped;

    @JsonProperty("updated")
    private int updated;

    @JsonProperty("rejected")
    private int rejected;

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

