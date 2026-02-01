package com.factory.events.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.time.Instant;

/**
 * DTO for incoming event in batch ingestion.
 * Note: receivedTime is NOT accepted from client - backend sets it.
 */
public class BatchEventRequest {

    @NotBlank(message = "eventId is required")
    @JsonProperty("eventId")
    private String eventId;

    @NotNull(message = "eventTime is required")
    @JsonProperty("eventTime")
    private Instant eventTime;

    @NotBlank(message = "machineId is required")
    @JsonProperty("machineId")
    private String machineId;

    @NotNull(message = "durationMs is required")
    @Min(value = 0, message = "durationMs must be >= 0")
    @JsonProperty("durationMs")
    private Long durationMs;

    @NotNull(message = "defectCount is required")
    @JsonProperty("defectCount")
    private Integer defectCount;

    @NotBlank(message = "factoryId is required")
    @JsonProperty("factoryId")
    private String factoryId;

    @NotBlank(message = "lineId is required")
    @JsonProperty("lineId")
    private String lineId;

    // Getters and Setters
    public String getEventId() {
        return eventId;
    }

    public void setEventId(String eventId) {
        this.eventId = eventId;
    }

    public Instant getEventTime() {
        return eventTime;
    }

    public void setEventTime(Instant eventTime) {
        this.eventTime = eventTime;
    }

    public String getMachineId() {
        return machineId;
    }

    public void setMachineId(String machineId) {
        this.machineId = machineId;
    }

    public Long getDurationMs() {
        return durationMs;
    }

    public void setDurationMs(Long durationMs) {
        this.durationMs = durationMs;
    }

    public Integer getDefectCount() {
        return defectCount;
    }

    public void setDefectCount(Integer defectCount) {
        this.defectCount = defectCount;
    }

    public String getFactoryId() {
        return factoryId;
    }

    public void setFactoryId(String factoryId) {
        this.factoryId = factoryId;
    }

    public String getLineId() {
        return lineId;
    }

    public void setLineId(String lineId) {
        this.lineId = lineId;
    }
}

