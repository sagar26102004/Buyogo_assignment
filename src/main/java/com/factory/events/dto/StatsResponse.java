package com.factory.events.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * Response for stats endpoint.
 */
public class StatsResponse {

    @JsonProperty("eventsCount")
    private long eventsCount;

    @JsonProperty("defectsCount")
    private long defectsCount;

    @JsonProperty("avgDefectRate")
    private double avgDefectRate;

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

