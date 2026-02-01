package com.factory.events.controller;

import com.factory.events.dto.BatchEventRequest;
import com.factory.events.service.EventService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Integration tests for EventController endpoints.
 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class EventControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private EventService eventService;

    private Instant baseTime;

    @BeforeEach
    void setUp() {
        baseTime = Instant.now();
    }

    @Test
    void testBatchIngest() throws Exception {
        BatchEventRequest request = createValidRequest("test-event-1", baseTime);
        List<BatchEventRequest> batch = List.of(request);

        mockMvc.perform(post("/events/batch")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(batch)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.accepted").value(1))
                .andExpect(jsonPath("$.deduped").value(0))
                .andExpect(jsonPath("$.rejected").value(0));
    }

    @Test
    void testGetStats() throws Exception {
        // Create some events first
        eventService.processBatch(List.of(
            createValidRequest("stat-event-1", baseTime, "machine-1", 100L, 5),
            createValidRequest("stat-event-2", baseTime.plusSeconds(10), "machine-1", 100L, 3)
        ));

        Instant start = baseTime.minus(1, ChronoUnit.HOURS);
        Instant end = baseTime.plus(1, ChronoUnit.HOURS);

        mockMvc.perform(get("/stats")
                .param("machineId", "machine-1")
                .param("start", start.toString())
                .param("end", end.toString()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.eventsCount").value(2))
                .andExpect(jsonPath("$.defectsCount").value(8))
                .andExpect(jsonPath("$.status").exists());
    }

    @Test
    void testGetTopDefectLines() throws Exception {
        // Create events for different lines
        eventService.processBatch(List.of(
            createValidRequest("line-event-1", baseTime, "machine-1", 100L, 10, "factory-1", "line-A"),
            createValidRequest("line-event-2", baseTime, "machine-2", 100L, 5, "factory-1", "line-A"),
            createValidRequest("line-event-3", baseTime, "machine-3", 100L, 2, "factory-1", "line-B")
        ));

        Instant from = baseTime.minus(1, ChronoUnit.HOURS);
        Instant to = baseTime.plus(1, ChronoUnit.HOURS);

        mockMvc.perform(get("/stats/top-defect-lines")
                .param("factoryId", "factory-1")
                .param("from", from.toString())
                .param("to", to.toString())
                .param("limit", "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].lineId").value("line-A"))
                .andExpect(jsonPath("$[0].totalDefects").value(15));
    }

    private BatchEventRequest createValidRequest(String eventId, Instant eventTime) {
        return createValidRequest(eventId, eventTime, "machine-1", 100L, 0, "factory-1", "line-1");
    }

    private BatchEventRequest createValidRequest(String eventId, Instant eventTime,
                                                 String machineId, Long durationMs, Integer defectCount) {
        return createValidRequest(eventId, eventTime, machineId, durationMs, defectCount, "factory-1", "line-1");
    }

    private BatchEventRequest createValidRequest(String eventId, Instant eventTime,
                                                 String machineId, Long durationMs, Integer defectCount,
                                                 String factoryId, String lineId) {
        BatchEventRequest request = new BatchEventRequest();
        request.setEventId(eventId);
        request.setEventTime(eventTime);
        request.setMachineId(machineId);
        request.setDurationMs(durationMs);
        request.setDefectCount(defectCount);
        request.setFactoryId(factoryId);
        request.setLineId(lineId);
        return request;
    }
}

