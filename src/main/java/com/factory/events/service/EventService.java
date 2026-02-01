package com.factory.events.service;

import com.factory.events.domain.Event;
import com.factory.events.dto.*;
import com.factory.events.repository.EventRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Service for event operations.
 * 
 * Thread-safety strategy:
 * - Uses @Transactional to ensure ACID properties
 * - Database unique constraint on eventId prevents duplicate inserts
 * - Repository methods are thread-safe (Spring Data JPA)
 * - No in-memory shared state
 */
@Service
public class EventService {

    private static final Logger logger = LoggerFactory.getLogger(EventService.class);

    private final EventRepository eventRepository;
    private final EventValidationService validationService;

    public EventService(EventRepository eventRepository, EventValidationService validationService) {
        this.eventRepository = eventRepository;
        this.validationService = validationService;
    }

    /**
     * Processes a batch of events with deduplication logic.
     * 
     * Deduplication rules:
     * 1. Same eventId + identical payload → ignore (deduped)
     * 2. Same eventId + different payload:
     *    - If incoming receivedTime is newer → update
     *    - If older → ignore
     * 
     * Thread-safety: Each event is processed in a transaction.
     * Database unique constraint on eventId ensures no race conditions.
     */
    @Transactional
    public BatchEventResponse processBatch(List<BatchEventRequest> requests) {
        int accepted = 0;
        int deduped = 0;
        int updated = 0;
        int rejected = 0;
        List<RejectedEvent> rejectedEvents = new ArrayList<>();

        Instant now = Instant.now();

        for (BatchEventRequest request : requests) {
            // Validate
            String validationError = validationService.validate(request);
            if (validationError != null) {
                rejected++;
                rejectedEvents.add(new RejectedEvent(request.getEventId(), validationError));
                continue;
            }

            // Check for existing event with same eventId
            Optional<Event> existingOpt = eventRepository.findByEventId(request.getEventId());

            if (existingOpt.isPresent()) {
                Event existing = existingOpt.get();
                
                // Create new event from request for comparison
                Event newEvent = createEventFromRequest(request, now);
                
                // Check if payload is identical (excluding eventId and receivedTime)
                if (existing.hasSamePayload(newEvent)) {
                    // Identical duplicate → dedupe
                    deduped++;
                    logger.debug("Deduped event: {}", request.getEventId());
                } else {
                    // Different payload → check receivedTime
                    if (now.isAfter(existing.getReceivedTime())) {
                        // Newer receivedTime → update
                        updateEvent(existing, newEvent);
                        eventRepository.save(existing);
                        updated++;
                        logger.debug("Updated event: {}", request.getEventId());
                    } else {
                        // Older receivedTime → ignore
                        deduped++;
                        logger.debug("Ignored older event: {}", request.getEventId());
                    }
                }
            } else {
                // New event → accept
                Event newEvent = createEventFromRequest(request, now);
                eventRepository.save(newEvent);
                accepted++;
                logger.debug("Accepted new event: {}", request.getEventId());
            }
        }

        return new BatchEventResponse(accepted, deduped, updated, rejected, rejectedEvents);
    }

    /**
     * Gets statistics for a machine within a time window.
     * 
     * @param machineId Machine identifier
     * @param start Start time (inclusive)
     * @param end End time (exclusive)
     * @return Statistics response
     */
    @Transactional(readOnly = true)
    public StatsResponse getStats(String machineId, Instant start, Instant end) {
        long eventsCount = eventRepository.countByMachineIdAndEventTimeRange(machineId, start, end);
        long defectsCount = eventRepository.sumDefectsByMachineIdAndEventTimeRange(machineId, start, end);

        // Calculate window hours
        double windowHours = ChronoUnit.SECONDS.between(start, end) / 3600.0;
        double avgDefectRate = windowHours > 0 ? defectsCount / windowHours : 0.0;

        // Determine status
        String status = avgDefectRate < 2.0 ? "Healthy" : "Warning";

        return new StatsResponse(eventsCount, defectsCount, avgDefectRate, status);
    }

    /**
     * Gets top defect lines for a factory within a time window.
     * 
     * @param factoryId Factory identifier
     * @param from Start time (inclusive)
     * @param to End time (exclusive)
     * @param limit Maximum number of results
     * @return List of top defect lines
     */
    @Transactional(readOnly = true)
    public List<TopDefectLineResponse> getTopDefectLines(String factoryId, Instant from, Instant to, int limit) {
        List<Object[]> results = eventRepository.findTopDefectLinesByFactoryAndTimeRange(factoryId, from, to);
        
        List<TopDefectLineResponse> responses = new ArrayList<>();
        int count = 0;
        
        for (Object[] row : results) {
            if (count >= limit) break;
            
            String lineId = (String) row[0];
            long totalDefects = ((Number) row[1]).longValue();
            long eventCount = ((Number) row[2]).longValue();
            
            // Calculate defects per 100 events, rounded to 2 decimals
            double defectsPercent = eventCount > 0 
                ? Math.round((totalDefects * 100.0 / eventCount) * 100.0) / 100.0 
                : 0.0;
            
            responses.add(new TopDefectLineResponse(lineId, totalDefects, eventCount, defectsPercent));
            count++;
        }
        
        return responses;
    }

    /**
     * Creates an Event entity from a BatchEventRequest.
     * Sets receivedTime to current time.
     */
    private Event createEventFromRequest(BatchEventRequest request, Instant receivedTime) {
        return new Event(
            request.getEventId(),
            request.getEventTime(),
            receivedTime,
            request.getMachineId(),
            request.getDurationMs(),
            request.getDefectCount(),
            request.getFactoryId(),
            request.getLineId()
        );
    }

    /**
     * Updates an existing event with new data.
     * Preserves the id and updates all other fields.
     */
    private void updateEvent(Event existing, Event newEvent) {
        existing.setEventTime(newEvent.getEventTime());
        existing.setReceivedTime(newEvent.getReceivedTime());
        existing.setMachineId(newEvent.getMachineId());
        existing.setDurationMs(newEvent.getDurationMs());
        existing.setDefectCount(newEvent.getDefectCount());
        existing.setFactoryId(newEvent.getFactoryId());
        existing.setLineId(newEvent.getLineId());
    }
}

