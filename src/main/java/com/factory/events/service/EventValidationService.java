package com.factory.events.service;

import com.factory.events.dto.BatchEventRequest;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.time.temporal.ChronoUnit;

/**
 * Service for validating events.
 * 
 * Validation rules:
 * 1. durationMs must be >= 0 and <= 6 hours (21,600,000 ms)
 * 2. eventTime must not be more than 15 minutes in the future
 */
@Service
public class EventValidationService {

    private static final long MAX_DURATION_MS = 6 * 60 * 60 * 1000L; // 6 hours
    private static final long MAX_FUTURE_MINUTES = 15;

    /**
     * Validates an event request.
     * 
     * @param request The event request to validate
     * @return null if valid, error message if invalid
     */
    public String validate(BatchEventRequest request) {
        if (request.getDurationMs() < 0) {
            return "durationMs must be >= 0";
        }
        
        if (request.getDurationMs() > MAX_DURATION_MS) {
            return "durationMs must be <= 6 hours (21,600,000 ms)";
        }

        Instant now = Instant.now();
        Instant maxFutureTime = now.plus(MAX_FUTURE_MINUTES, ChronoUnit.MINUTES);
        
        if (request.getEventTime().isAfter(maxFutureTime)) {
            return "eventTime cannot be more than 15 minutes in the future";
        }

        return null; // Valid
    }
}

