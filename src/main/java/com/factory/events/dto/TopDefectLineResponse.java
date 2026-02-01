package com.factory.events.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.v3.oas.annotations.media.Schema;

/**
 * Response item for top defect lines endpoint.
 */
@Schema(description = "Top defect line information")
public class TopDefectLineResponse {

    @Schema(description = "Production line identifier", example = "LINE-01")
    @JsonProperty("lineId")
    private String lineId;

    @Schema(description = "Total number of defects for this line", example = "150")
    @JsonProperty("totalDefects")
    private long totalDefects;

    @Schema(description = "Total number of events for this line", example = "500")
    @JsonProperty("eventCount")
    private long eventCount;

    @Schema(description = "Percentage of defects (totalDefects / eventCount * 100)", example = "30.0")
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

