package com.factory.events.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.time.Instant;

/**
 * DTO for incoming event in batch ingestion.
 * Note: receivedTime is NOT accepted from client - backend sets it.
 */
@Schema(description = "Event request for batch ingestion")
public class BatchEventRequest {

    @Schema(description = "Unique event identifier (used for deduplication)", requiredMode = Schema.RequiredMode.REQUIRED, example = "EVT-2024-001")
    @NotBlank(message = "eventId is required")
    @JsonProperty("eventId")
    private String eventId;

    @Schema(description = "When the event occurred (ISO-8601 format)", requiredMode = Schema.RequiredMode.REQUIRED, example = "2024-01-01T10:30:00Z")
    @NotNull(message = "eventTime is required")
    @JsonProperty("eventTime")
    private Instant eventTime;

    @Schema(description = "Machine identifier", requiredMode = Schema.RequiredMode.REQUIRED, example = "MACHINE-001")
    @NotBlank(message = "machineId is required")
    @JsonProperty("machineId")
    private String machineId;

    @Schema(description = "Duration in milliseconds (must be >= 0)", requiredMode = Schema.RequiredMode.REQUIRED, example = "3600000")
    @NotNull(message = "durationMs is required")
    @Min(value = 0, message = "durationMs must be >= 0")
    @JsonProperty("durationMs")
    private Long durationMs;

    @Schema(description = "Number of defects (-1 means UNKNOWN)", requiredMode = Schema.RequiredMode.REQUIRED, example = "5")
    @NotNull(message = "defectCount is required")
    @JsonProperty("defectCount")
    private Integer defectCount;

    @Schema(description = "Factory identifier", requiredMode = Schema.RequiredMode.REQUIRED, example = "FACTORY-A")
    @NotBlank(message = "factoryId is required")
    @JsonProperty("factoryId")
    private String factoryId;

    @Schema(description = "Production line identifier", requiredMode = Schema.RequiredMode.REQUIRED, example = "LINE-01")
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

