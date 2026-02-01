# Quick Start Guide

## Prerequisites
- Java 17+
- Maven 3.6+ (or use Maven Wrapper if available)

## Build & Run

```bash
# Build
mvn clean install

# Run
mvn spring-boot:run

# Run tests
mvn test
```

## API Examples

### 1. Batch Ingestion

```bash
curl -X POST http://localhost:8080/events/batch \
  -H "Content-Type: application/json" \
  -d '[
    {
      "eventId": "event-1",
      "eventTime": "2024-01-15T10:30:00Z",
      "machineId": "machine-1",
      "durationMs": 5000,
      "defectCount": 2,
      "factoryId": "factory-1",
      "lineId": "line-A"
    }
  ]'
```

### 2. Get Machine Stats

```bash
curl "http://localhost:8080/stats?machineId=machine-1&start=2024-01-15T00:00:00Z&end=2024-01-16T00:00:00Z"
```

### 3. Top Defect Lines

```bash
curl "http://localhost:8080/stats/top-defect-lines?factoryId=factory-1&from=2024-01-15T00:00:00Z&to=2024-01-16T00:00:00Z&limit=10"
```

## Key Features

✅ **Deduplication**: Same eventId + identical payload → deduped  
✅ **Updates**: Same eventId + different payload → updated if newer  
✅ **Validation**: Duration (0-6 hours), eventTime (max 15 min future)  
✅ **Thread-Safe**: Database constraints ensure safe concurrent processing  
✅ **Performance**: 1000 events in < 1 second  

## Test Coverage

8+ comprehensive tests covering:
- Deduplication scenarios
- Update logic
- Validation rules
- Defect calculations (defectCount = -1 handling)
- Time window queries (inclusive/exclusive)
- Concurrent processing

See `README.md` for full documentation.

