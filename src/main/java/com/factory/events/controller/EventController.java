package com.factory.events.controller;

import com.factory.events.dto.*;
import com.factory.events.service.EventService;
import jakarta.validation.Valid;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.Instant;
import java.util.List;

/**
 * REST controller for event operations.
 * 
 * Endpoints:
 * - POST /events/batch - Batch ingestion
 * - GET /stats - Machine statistics
 * - GET /stats/top-defect-lines - Top defect lines by factory
 */
@RestController
@RequestMapping("/events")
public class EventController {

    private final EventService eventService;

    public EventController(EventService eventService) {
        this.eventService = eventService;
    }

    /**
     * Batch ingestion endpoint.
     * Accepts a JSON array of events (100s-1000s).
     * 
     * @param requests List of event requests
     * @return Batch processing results
     */
    @PostMapping("/batch")
    public ResponseEntity<BatchEventResponse> batchIngest(
            @Valid @RequestBody List<BatchEventRequest> requests) {
        
        BatchEventResponse response = eventService.processBatch(requests);
        return ResponseEntity.ok(response);
    }

    /**
     * Statistics endpoint for a machine.
     * 
     * @param machineId Machine identifier (required)
     * @param start Start time, inclusive (required, ISO-8601 format)
     * @param end End time, exclusive (required, ISO-8601 format)
     * @return Statistics response
     */
    @GetMapping("/stats")
    public ResponseEntity<StatsResponse> getStats(
            @RequestParam("machineId") String machineId,
            @RequestParam("start") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) Instant start,
            @RequestParam("end") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) Instant end) {
        
        StatsResponse response = eventService.getStats(machineId, start, end);
        return ResponseEntity.ok(response);
    }

    /**
     * Top defect lines endpoint for a factory.
     * 
     * @param factoryId Factory identifier (required)
     * @param from Start time, inclusive (required, ISO-8601 format)
     * @param to End time, exclusive (required, ISO-8601 format)
     * @param limit Maximum number of results (default: 10)
     * @return List of top defect lines
     */
    @GetMapping("/stats/top-defect-lines")
    public ResponseEntity<List<TopDefectLineResponse>> getTopDefectLines(
            @RequestParam("factoryId") String factoryId,
            @RequestParam("from") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) Instant from,
            @RequestParam("to") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) Instant to,
            @RequestParam(value = "limit", defaultValue = "10") int limit) {
        
        List<TopDefectLineResponse> response = eventService.getTopDefectLines(factoryId, from, to, limit);
        return ResponseEntity.ok(response);
    }
}

