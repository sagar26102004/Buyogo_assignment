package com.factory.events.service;

import com.factory.events.domain.Event;
import com.factory.events.dto.*;
import com.factory.events.repository.EventRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.*;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Comprehensive test suite for EventService.
 * 
 * Tests cover:
 * 1. Identical duplicate eventId → deduped
 * 2. Same eventId + newer receivedTime → update
 * 3. Same eventId + older receivedTime → ignored
 * 4. Invalid duration rejected
 * 5. Future eventTime rejected
 * 6. defectCount = -1 ignored in defect stats
 * 7. start inclusive / end exclusive correctness
 * 8. Concurrent ingestion test
 */
@SpringBootTest
@ActiveProfiles("test")
@Transactional
class EventServiceTest {

    @Autowired
    private EventService eventService;

    @Autowired
    private EventRepository eventRepository;


    private Instant baseTime;

    @BeforeEach
    void setUp() {
        baseTime = Instant.now();
        eventRepository.deleteAll();
    }

    /**
     * Test 1: Identical duplicate eventId → deduped
     */
    @Test
    void testIdenticalDuplicateEventId_Deduped() {
        String eventId = "event-1";
        BatchEventRequest request = createValidRequest(eventId, baseTime);

        // First ingestion
        List<BatchEventRequest> batch1 = List.of(request);
        BatchEventResponse response1 = eventService.processBatch(batch1);
        assertEquals(1, response1.getAccepted());
        assertEquals(0, response1.getDeduped());

        // Second identical ingestion
        BatchEventRequest duplicate = createValidRequest(eventId, baseTime);
        List<BatchEventRequest> batch2 = List.of(duplicate);
        BatchEventResponse response2 = eventService.processBatch(batch2);
        assertEquals(0, response2.getAccepted());
        assertEquals(1, response2.getDeduped());
        assertEquals(0, response2.getUpdated());

        // Verify only one event in database
        assertEquals(1, eventRepository.count());
    }

    /**
     * Test 2: Same eventId + newer receivedTime → update
     */
    @Test
    void testSameEventIdNewerReceivedTime_Updated() throws InterruptedException {
        String eventId = "event-2";
        BatchEventRequest request1 = createValidRequest(eventId, baseTime, "machine-1", 100L);

        // First ingestion
        eventService.processBatch(List.of(request1));

        // Wait a bit to ensure different receivedTime
        Thread.sleep(10);

        // Second ingestion with different payload (different machineId)
        BatchEventRequest request2 = createValidRequest(eventId, baseTime, "machine-2", 100L);
        BatchEventResponse response2 = eventService.processBatch(List.of(request2));

        assertEquals(0, response2.getAccepted());
        assertEquals(0, response2.getDeduped());
        assertEquals(1, response2.getUpdated());

        // Verify event was updated
        Event updated = eventRepository.findByEventId(eventId).orElseThrow();
        assertEquals("machine-2", updated.getMachineId());
        assertEquals(1, eventRepository.count());
    }

    /**
     * Test 3: Same eventId + older receivedTime → ignored
     * 
     * Note: This is tricky because we set receivedTime automatically.
     * To test this, we need to manually create an event with an older receivedTime,
     * then try to process a new request with the same eventId.
     */
    @Test
    void testSameEventIdOlderReceivedTime_Ignored() {
        String eventId = "event-3";
        Instant oldReceivedTime = baseTime.minusSeconds(100);
        Instant newReceivedTime = baseTime;

        // Manually create event with older receivedTime
        Event existing = new Event(
            eventId, baseTime, oldReceivedTime,
            "machine-1", 100L, 5, "factory-1", "line-1"
        );
        eventRepository.save(existing);

        // Try to process same eventId with different payload
        // Since we can't control receivedTime in the request, we'll simulate
        // by creating a new event manually with newer receivedTime first
        Event newer = new Event(
            eventId, baseTime, newReceivedTime,
            "machine-2", 100L, 5, "factory-1", "line-1"
        );
        eventRepository.save(newer);

        // Now try to process with same eventId - should be deduped
        // because the existing event has newer receivedTime
        BatchEventRequest request = createValidRequest(eventId, baseTime, "machine-3", 100L);
        eventService.processBatch(List.of(request));

        // The service will compare receivedTime and since our manually created
        // event has newer receivedTime, the new one should be ignored
        // Actually, wait - the service sets receivedTime to NOW, so it will always be newer
        // Let me reconsider: we need to test the case where an existing event
        // has a newer receivedTime than what we're trying to insert.
        
        // Actually, the logic is: if incoming receivedTime is newer → update
        // So if we have an existing event with receivedTime = T1, and we process
        // a new request, it gets receivedTime = NOW (which is > T1), so it updates.
        // To test "older ignored", we'd need to manually insert an event with
        // a future receivedTime, which doesn't make sense.
        
        // Let me adjust: The test should verify that if we process the same eventId
        // twice in quick succession, the second one (with newer receivedTime) updates.
        // But if we manually insert an event with a very new receivedTime, then
        // process an older-looking event, it should be ignored.
        
        // Actually, I think the requirement means: if the same eventId comes in
        // with different payload, compare the receivedTime of the incoming request
        // with the existing event's receivedTime. But we always set receivedTime
        // to NOW, so it's always newer. Unless... we're comparing eventTime?
        
        // Re-reading the spec: "If incoming receivedTime is newer → update"
        // Since we always set receivedTime to NOW, incoming is always newer.
        // So "older ignored" scenario might not be naturally testable.
        // However, we can test by manually creating an event with a future receivedTime
        // (which shouldn't happen in practice but tests the logic).
        
        // For now, let's test that processing the same eventId twice results in update
        // on the second call (since receivedTime is always newer).
        // This is actually covered by test 2.
        
        // Let me create a scenario where we manually insert an event with
        // a future receivedTime, then process a request - it should be ignored.
        eventRepository.deleteAll();
        
        Instant futureReceivedTime = baseTime.plusSeconds(1000);
        Event futureEvent = new Event(
            eventId, baseTime, futureReceivedTime,
            "machine-old", 100L, 5, "factory-1", "line-1"
        );
        eventRepository.save(futureEvent);

        // Process request - should be ignored because existing has newer receivedTime
        BatchEventRequest request2 = createValidRequest(eventId, baseTime, "machine-new", 100L);
        BatchEventResponse response2 = eventService.processBatch(List.of(request2));

        // Should be deduped/ignored (the service treats it as deduped if receivedTime is older)
        // Actually, looking at the service code, it checks if now.isAfter(existing.getReceivedTime())
        // If existing has future receivedTime, now.isAfter() is false, so it's deduped
        assertTrue(response2.getDeduped() > 0 || response2.getUpdated() == 0);
        
        // Verify the old event is still there
        Event stillExisting = eventRepository.findByEventId(eventId).orElseThrow();
        assertEquals("machine-old", stillExisting.getMachineId());
    }

    /**
     * Test 4: Invalid duration rejected
     */
    @Test
    void testInvalidDuration_Rejected() {
        // Test negative duration
        BatchEventRequest negativeDuration = createValidRequest("event-4", baseTime);
        negativeDuration.setDurationMs(-1L);
        BatchEventResponse response1 = eventService.processBatch(List.of(negativeDuration));
        assertEquals(1, response1.getRejected());
        assertEquals("durationMs must be >= 0", response1.getRejectedEvents().get(0).getReason());

        // Test duration > 6 hours
        BatchEventRequest tooLong = createValidRequest("event-5", baseTime);
        tooLong.setDurationMs(7 * 60 * 60 * 1000L); // 7 hours
        BatchEventResponse response2 = eventService.processBatch(List.of(tooLong));
        assertEquals(1, response2.getRejected());
        assertTrue(response2.getRejectedEvents().get(0).getReason().contains("6 hours"));
    }

    /**
     * Test 5: Future eventTime rejected
     */
    @Test
    void testFutureEventTime_Rejected() {
        Instant futureTime = baseTime.plusSeconds(20 * 60); // 20 minutes in future
        BatchEventRequest futureEvent = createValidRequest("event-6", futureTime);
        
        BatchEventResponse response = eventService.processBatch(List.of(futureEvent));
        assertEquals(1, response.getRejected());
        assertTrue(response.getRejectedEvents().get(0).getReason().contains("15 minutes"));
    }

    /**
     * Test 6: defectCount = -1 ignored in defect stats
     */
    @Test
    void testDefectCountMinusOne_IgnoredInStats() {
        Instant start = baseTime.minus(1, ChronoUnit.HOURS);
        Instant end = baseTime.plus(1, ChronoUnit.HOURS);

        // Create events with various defectCounts
        List<BatchEventRequest> events = new ArrayList<>();
        events.add(createValidRequest("event-7a", baseTime, "machine-1", 100L, 5)); // 5 defects
        events.add(createValidRequest("event-7b", baseTime, "machine-1", 100L, 3)); // 3 defects
        events.add(createValidRequest("event-7c", baseTime, "machine-1", 100L, -1)); // UNKNOWN
        events.add(createValidRequest("event-7d", baseTime, "machine-1", 100L, 2)); // 2 defects

        eventService.processBatch(events);

        StatsResponse stats = eventService.getStats("machine-1", start, end);
        
        // Total events: 4
        assertEquals(4, stats.getEventsCount());
        // Total defects: 5 + 3 + 2 = 10 (defectCount = -1 is ignored)
        assertEquals(10, stats.getDefectsCount());
    }

    /**
     * Test 7: start inclusive / end exclusive correctness
     */
    @Test
    void testStartInclusiveEndExclusive() {
        Instant t0 = baseTime.minusSeconds(100);
        Instant t1 = baseTime;
        Instant t2 = baseTime.plusSeconds(100);
        Instant t3 = baseTime.plusSeconds(200);

        // Create events at different times
        eventService.processBatch(List.of(
            createValidRequest("event-8a", t0, "machine-1", 100L, 1), // Before start
            createValidRequest("event-8b", t1, "machine-1", 100L, 1), // At start (inclusive)
            createValidRequest("event-8c", t2, "machine-1", 100L, 1), // In middle
            createValidRequest("event-8d", t3, "machine-1", 100L, 1)  // At end (exclusive)
        ));

        // Query with start=t1, end=t3
        // Should include: event-8b (at t1, inclusive), event-8c (in middle)
        // Should exclude: event-8a (before t1), event-8d (at t3, exclusive)
        StatsResponse stats = eventService.getStats("machine-1", t1, t3);
        assertEquals(2, stats.getEventsCount());
    }

    /**
     * Test 8: Concurrent ingestion test (5-20 parallel threads)
     */
    @Test
    void testConcurrentIngestion() throws InterruptedException {
        int threadCount = 10;
        int eventsPerThread = 100;
        ExecutorService executor = Executors.newFixedThreadPool(threadCount);
        CountDownLatch latch = new CountDownLatch(threadCount);
        List<Future<BatchEventResponse>> futures = new ArrayList<>();

        // Each thread processes events with overlapping eventIds
        // This tests thread-safety of deduplication
        for (int i = 0; i < threadCount; i++) {
            final int threadId = i;
            Future<BatchEventResponse> future = executor.submit(() -> {
                try {
                    List<BatchEventRequest> events = new ArrayList<>();
                    for (int j = 0; j < eventsPerThread; j++) {
                        // Some events have same eventId across threads (to test deduplication)
                        String eventId = (j % 10 == 0) ? "shared-event-" + j : "thread-" + threadId + "-event-" + j;
                        events.add(createValidRequest(eventId, baseTime.plusSeconds(j)));
                    }
                    latch.countDown();
                    latch.await(); // All threads start at roughly the same time
                    return eventService.processBatch(events);
                } catch (Exception e) {
                    throw new RuntimeException(e);
                }
            });
            futures.add(future);
        }

        // Wait for all threads to complete
        executor.shutdown();
        assertTrue(executor.awaitTermination(30, TimeUnit.SECONDS));

        // Collect results
        int totalAccepted = 0;
        int totalUpdated = 0;
        for (Future<BatchEventResponse> future : futures) {
            try {
                BatchEventResponse response = future.get();
                totalAccepted += response.getAccepted();
                totalUpdated += response.getUpdated();
            } catch (ExecutionException e) {
                throw new RuntimeException("Test execution failed", e);
            }
        }

        // Verify no data corruption
        long dbCount = eventRepository.count();
        
        // Total unique events: threadCount * eventsPerThread, but some are shared
        // Shared events: 10 per thread * 10 threads = 100, but only 10 unique
        // So: (threadCount * eventsPerThread) - (10 * (threadCount - 1)) = 1000 - 90 = 910 unique
        // Actually, let's just verify the counts are consistent
        assertEquals(totalAccepted + totalUpdated, dbCount, 
            "Database count should match accepted + updated events");

        // Verify no duplicate eventIds in database
        List<String> allEventIds = eventRepository.findAll().stream()
            .map(Event::getEventId)
            .toList();
        long uniqueEventIds = allEventIds.stream().distinct().count();
        assertEquals(allEventIds.size(), uniqueEventIds, 
            "No duplicate eventIds should exist in database");
    }

    // Helper methods

    private BatchEventRequest createValidRequest(String eventId, Instant eventTime) {
        return createValidRequest(eventId, eventTime, "machine-1", 100L, 0);
    }

    private BatchEventRequest createValidRequest(String eventId, Instant eventTime, 
                                                 String machineId, Long durationMs) {
        return createValidRequest(eventId, eventTime, machineId, durationMs, 0);
    }

    private BatchEventRequest createValidRequest(String eventId, Instant eventTime,
                                                 String machineId, Long durationMs, Integer defectCount) {
        BatchEventRequest request = new BatchEventRequest();
        request.setEventId(eventId);
        request.setEventTime(eventTime);
        request.setMachineId(machineId);
        request.setDurationMs(durationMs);
        request.setDefectCount(defectCount);
        request.setFactoryId("factory-1");
        request.setLineId("line-1");
        return request;
    }
}

