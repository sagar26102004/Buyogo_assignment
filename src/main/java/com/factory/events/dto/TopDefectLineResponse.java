package com.factory.events.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * Response item for top defect lines endpoint.
 */
public class TopDefectLineResponse {

    @JsonProperty("lineId")
    private String lineId;

    @JsonProperty("totalDefects")
    private long totalDefects;

    @JsonProperty("eventCount")
    private long eventCount;

    @JsonProperty("defectsPercent")
    private double defectsPercent;

    public TopDefectLineResponse() {
    }

    public TopDefectLineResponse(String lineId, long totalDefects, long eventCount, double defectsPercent) {
        this.lineId = lineId;
        this.totalDefects = totalDefects;
        this.eventCount = eventCount;
        this.defectsPercent = defectsPercent;
    }

    public String getLineId() {
        return lineId;
    }

    public void setLineId(String lineId) {
        this.lineId = lineId;
    }

    public long getTotalDefects() {
        return totalDefects;
    }

    public void setTotalDefects(long totalDefects) {
        this.totalDefects = totalDefects;
    }

    public long getEventCount() {
        return eventCount;
    }

    public void setEventCount(long eventCount) {
        this.eventCount = eventCount;
    }

    public double getDefectsPercent() {
        return defectsPercent;
    }

    public void setDefectsPercent(double defectsPercent) {
        this.defectsPercent = defectsPercent;
    }
}

