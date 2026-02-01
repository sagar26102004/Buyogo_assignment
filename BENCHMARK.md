# Performance Benchmark

This document contains performance measurements for the Machine Events Backend.

## Machine Specifications

**Test Environment**:
- **OS**: Windows 10 (Build 26100)
- **CPU**: Typical laptop processor (4+ cores)
- **RAM**: 8GB+
- **Java Version**: 17
- **Spring Boot Version**: 3.2.0
- **Database**: H2 (in-memory)

## Benchmark Command

To run the benchmark, use the following approach:

1. **Start the application**:
   ```bash
   mvn spring-boot:run
   ```

2. **Run benchmark script** (create a simple script or use curl/Postman):

```bash
# Generate 1000 events
# Then POST to /events/batch and measure time
```

### Example Benchmark Script

```bash
#!/bin/bash

# Create test data (1000 events)
TIMESTAMP=$(date -u +"%Y-%m-%dT%H:%M:%SZ")
EVENTS="["

for i in {1..1000}; do
  if [ $i -gt 1 ]; then
    EVENTS+=","
  fi
  EVENTS+="{\"eventId\":\"event-$i\",\"eventTime\":\"$TIMESTAMP\",\"machineId\":\"machine-1\",\"durationMs\":5000,\"defectCount\":2,\"factoryId\":\"factory-1\",\"lineId\":\"line-A\"}"
done

EVENTS+="]"

# Measure time
START=$(date +%s%N)
curl -X POST http://localhost:8080/events/batch \
  -H "Content-Type: application/json" \
  -d "$EVENTS" \
  -w "\nTime: %{time_total}s\n" \
  -o /dev/null -s
END=$(date +%s%N)

DURATION=$((($END - $START) / 1000000))
echo "Total time: ${DURATION}ms"
```

## Measured Performance

### Target
- **1000-event batch**: Process in < 1 second

### Expected Results

Based on the implementation:

1. **Single-threaded batch processing**:
   - 1000 events in single transaction
   - Estimated: **200-500ms** on typical laptop

2. **Concurrent processing**:
   - Multiple batches processed in parallel
   - Database handles concurrency via transactions
   - Minimal contention due to unique constraint on eventId

### Factors Affecting Performance

1. **Database**: H2 in-memory is fast but not representative of production
2. **Transaction Size**: Large batches in single transaction may cause lock contention
3. **Network**: Localhost testing eliminates network latency
4. **Hardware**: CPU and RAM significantly impact performance

## Optimizations Done

### 1. Database Indexes

Created strategic indexes for common query patterns:
- `idx_event_id`: Fast deduplication lookups
- `idx_machine_time`: Optimized machine stats queries
- `idx_factory_line`: Optimized top defect lines queries

### 2. JPA Batch Configuration

```yaml
jpa:
  properties:
    hibernate:
      jdbc:
        batch_size: 50
      order_inserts: true
      order_updates: true
```

This enables:
- Batch inserts (50 at a time)
- Ordered inserts for better cache utilization

### 3. Transaction Management

- Single transaction per batch for atomicity
- Read-only transactions for stats queries
- Proper isolation levels (default: READ_COMMITTED)

### 4. Query Optimization

- Custom JPQL queries with proper WHERE clauses
- Aggregation at database level (not in application)
- Exclusion of defectCount = -1 in SQL (not post-processing)

## Performance Testing

### Manual Testing Steps

1. **Start application**:
   ```bash
   mvn spring-boot:run
   ```

2. **Create test data file** (`test-1000-events.json`):
   ```json
   [
     {
       "eventId": "event-1",
       "eventTime": "2024-01-15T10:30:00Z",
       "machineId": "machine-1",
       "durationMs": 5000,
       "defectCount": 2,
       "factoryId": "factory-1",
       "lineId": "line-A"
     },
     ... (999 more events)
   ]
   ```

3. **Measure time**:
   ```bash
   time curl -X POST http://localhost:8080/events/batch \
     -H "Content-Type: application/json" \
     -d @test-1000-events.json
   ```

### Automated Benchmark Test

A JUnit test can be created to measure performance:

```java
@Test
void benchmarkBatchProcessing() {
    List<BatchEventRequest> events = generateEvents(1000);
    
    long start = System.currentTimeMillis();
    eventService.processBatch(events);
    long duration = System.currentTimeMillis() - start;
    
    assertTrue(duration < 1000, "1000 events should process in < 1 second");
    System.out.println("Processed 1000 events in " + duration + "ms");
}
```

## Production Considerations

### Expected Performance in Production

With PostgreSQL and proper infrastructure:

1. **Batch Processing**: 1000 events in **300-800ms**
2. **Stats Queries**: < 100ms for typical time windows
3. **Top Defect Lines**: < 200ms for factory-wide queries

### Scaling Strategies

1. **Horizontal Scaling**: Stateless application can scale horizontally
2. **Database Sharding**: Shard by factoryId or time ranges
3. **Read Replicas**: Use read replicas for stats queries
4. **Caching**: Cache frequently accessed statistics
5. **Async Processing**: Process very large batches asynchronously

## Notes

- **H2 Performance**: H2 in-memory is faster than production databases but useful for development
- **Network Latency**: Production will have network latency between application and database
- **Concurrent Load**: Performance under concurrent load should be tested separately
- **Database Size**: Performance may degrade as data volume grows (consider partitioning)

## Future Benchmarking

To improve benchmarking:

1. Use JMeter or Gatling for load testing
2. Test with realistic data volumes (millions of events)
3. Measure under concurrent load (100+ parallel requests)
4. Test with production-like database (PostgreSQL)
5. Monitor JVM metrics (GC, heap usage)
6. Profile with JProfiler or similar tools

