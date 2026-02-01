package com.factory.events.controller;

import com.factory.events.dto.*;
import com.factory.events.service.EventService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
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
@Tag(name = "Events", description = "APIs for ingesting and querying factory machine events")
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
    @Operation(
            summary = "Batch event ingestion",
            description = "Accepts a JSON array of events (typically 100s-1000s) for batch processing. " +
                    "Events are validated, deduplicated, and stored. Duplicate events (same eventId) are " +
                    "handled according to deduplication rules."
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Batch processed successfully",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = BatchEventResponse.class),
                            examples = @ExampleObject(value = "{\"accepted\": 95, \"deduped\": 3, \"updated\": 2, \"rejected\": 0, \"rejectedEvents\": []}")
                    )
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Invalid request body or validation errors",
                    content = @Content(mediaType = "application/json")
            )
    })
    @PostMapping("/batch")
    public ResponseEntity<BatchEventResponse> batchIngest(
            @Parameter(
                    description = "List of event requests to process",
                    required = true,
                    schema = @Schema(implementation = BatchEventRequest.class)
            )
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
    @Operation(
            summary = "Get machine statistics",
            description = "Retrieves statistics for a specific machine within a time range. " +
                    "Returns event count, total defects, average defect rate, and machine status."
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Statistics retrieved successfully",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = StatsResponse.class),
                            examples = @ExampleObject(value = "{\"eventsCount\": 150, \"defectsCount\": 25, \"avgDefectRate\": 0.1667, \"status\": \"OPERATIONAL\"}")
                    )
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Invalid parameters (e.g., invalid date format, start >= end)",
                    content = @Content(mediaType = "application/json")
            )
    })
    @GetMapping("/stats")
    public ResponseEntity<StatsResponse> getStats(
            @Parameter(description = "Machine identifier", required = true, example = "MACHINE-001")
            @RequestParam("machineId") String machineId,
            @Parameter(description = "Start time (inclusive), ISO-8601 format", required = true, example = "2024-01-01T00:00:00Z")
            @RequestParam("start") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) Instant start,
            @Parameter(description = "End time (exclusive), ISO-8601 format", required = true, example = "2024-01-02T00:00:00Z")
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
    @Operation(
            summary = "Get top defect lines by factory",
            description = "Retrieves the top production lines with the highest defect rates for a specific factory " +
                    "within a time range. Results are sorted by total defects in descending order."
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Top defect lines retrieved successfully",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = TopDefectLineResponse.class)
                    )
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Invalid parameters (e.g., invalid date format, from >= to)",
                    content = @Content(mediaType = "application/json")
            )
    })
    @GetMapping("/stats/top-defect-lines")
    public ResponseEntity<List<TopDefectLineResponse>> getTopDefectLines(
            @Parameter(description = "Factory identifier", required = true, example = "FACTORY-A")
            @RequestParam("factoryId") String factoryId,
            @Parameter(description = "Start time (inclusive), ISO-8601 format", required = true, example = "2024-01-01T00:00:00Z")
            @RequestParam("from") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) Instant from,
            @Parameter(description = "End time (exclusive), ISO-8601 format", required = true, example = "2024-01-02T00:00:00Z")
            @RequestParam("to") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) Instant to,
            @Parameter(description = "Maximum number of results to return", example = "10")
            @RequestParam(value = "limit", defaultValue = "10") int limit) {
        
        List<TopDefectLineResponse> response = eventService.getTopDefectLines(factoryId, from, to, limit);
        return ResponseEntity.ok(response);
    }
}

