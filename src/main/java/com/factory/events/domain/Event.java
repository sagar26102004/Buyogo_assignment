package com.factory.events.domain;

import jakarta.persistence.*;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import java.time.Instant;

/**
 * Event entity representing a factory machine event.
 * 
 * Thread-safety: JPA handles entity lifecycle. Database constraints
 * (unique constraint on eventId) ensure data integrity under concurrency.
 */
@Entity
@Table(name = "events", 
       indexes = {
           @Index(name = "idx_event_id", columnList = "eventId"),
           @Index(name = "idx_machine_time", columnList = "machineId, eventTime"),
           @Index(name = "idx_factory_line", columnList = "factoryId, lineId, eventTime")
       },
       uniqueConstraints = {
           @UniqueConstraint(name = "uk_event_id", columnNames = "eventId")
       })
public class Event {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * Unique event identifier. Used for deduplication.
     * Database unique constraint prevents duplicate eventIds.
     */
    @NotNull
    @Column(nullable = false, unique = true, length = 255)
    private String eventId;

    /**
     * When the event occurred (from the machine).
     * Used for query time windows.
     */
    @NotNull
    @Column(nullable = false)
    private Instant eventTime;

    /**
     * When the event was received by the backend.
     * Set automatically by the backend, never from client input.
     * Used for ordering updates when same eventId arrives with different payloads.
     */
    @NotNull
    @Column(nullable = false)
    private Instant receivedTime;

    @NotNull
    @Column(nullable = false, length = 255)
    private String machineId;

    /**
     * Duration in milliseconds.
     * Must be >= 0 and <= 6 hours (21,600,000 ms).
     */
    @NotNull
    @Min(0)
    @Column(nullable = false)
    private Long durationMs;

    /**
     * Number of defects. -1 means UNKNOWN and should be ignored in defect calculations.
     */
    @NotNull
    @Column(nullable = false)
    private Integer defectCount;

    @NotNull
    @Column(nullable = false, length = 255)
    private String factoryId;

    @NotNull
    @Column(nullable = false, length = 255)
    private String lineId;

    // Default constructor for JPA
    public Event() {
    }

    // Constructor for creating events
    public Event(String eventId, Instant eventTime, Instant receivedTime, 
                 String machineId, Long durationMs, Integer defectCount,
                 String factoryId, String lineId) {
        this.eventId = eventId;
        this.eventTime = eventTime;
        this.receivedTime = receivedTime;
        this.machineId = machineId;
        this.durationMs = durationMs;
        this.defectCount = defectCount;
        this.factoryId = factoryId;
        this.lineId = lineId;
    }

    // Getters and Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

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

    public Instant getReceivedTime() {
        return receivedTime;
    }

    public void setReceivedTime(Instant receivedTime) {
        this.receivedTime = receivedTime;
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

    /**
     * Checks if this event has the same payload as another event
     * (excluding eventId, receivedTime, and id).
     * Used for deduplication logic.
     */
    public boolean hasSamePayload(Event other) {
        if (other == null) return false;
        return this.eventTime.equals(other.eventTime) &&
               this.machineId.equals(other.machineId) &&
               this.durationMs.equals(other.durationMs) &&
               this.defectCount.equals(other.defectCount) &&
               this.factoryId.equals(other.factoryId) &&
               this.lineId.equals(other.lineId);
    }

    @Override
    public String toString() {
        return "Event{" +
                "id=" + id +
                ", eventId='" + eventId + '\'' +
                ", eventTime=" + eventTime +
                ", receivedTime=" + receivedTime +
                ", machineId='" + machineId + '\'' +
                ", durationMs=" + durationMs +
                ", defectCount=" + defectCount +
                ", factoryId='" + factoryId + '\'' +
                ", lineId='" + lineId + '\'' +
                '}';
    }
}

