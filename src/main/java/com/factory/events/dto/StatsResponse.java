package com.factory.events.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.v3.oas.annotations.media.Schema;

/**
 * Response for stats endpoint.
 */
@Schema(description = "Machine statistics response")
public class StatsResponse {

    @Schema(description = "Total number of events for the machine in the time range", example = "150")
    @JsonProperty("eventsCount")
    private long eventsCount;

    @Schema(description = "Total number of defects across all events", example = "25")
    @JsonProperty("defectsCount")
    private long defectsCount;

    @Schema(description = "Average defect rate (defects per event)", example = "0.1667")
    @JsonProperty("avgDefectRate")
    private double avgDefectRate;

    @Schema(description = "Machine status (e.g., OPERATIONAL, MAINTENANCE)", example = "OPERATIONAL")
    @JsonProperty("status")
    private String status;

    public StatsResponse() {
    }

    public StatsResponse(long eventsCount, long defectsCount, double avgDefectRate, String status) {
        this.eventsCount = eventsCount;
        this.defectsCount = defectsCount;
        this.avgDefectRate = avgDefectRate;
        this.status = status;
    }

    public long getEventsCount() {
        return eventsCount;
    }

    public void setEventsCount(long eventsCount) {
        this.eventsCount = eventsCount;
    }

    public long getDefectsCount() {
        return defectsCount;
    }

    public void setDefectsCount(long defectsCount) {
        this.defectsCount = defectsCount;
    }

    public double getAvgDefectRate() {
        return avgDefectRate;
    }

    public void setAvgDefectRate(double avgDefectRate) {
        this.avgDefectRate = avgDefectRate;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }
}

