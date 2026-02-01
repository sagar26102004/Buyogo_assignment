# Machine Events Backend

A production-grade Spring Boot application for ingesting and querying factory machine events with deduplication, validation, and statistics.

## Architecture

### Overview

The application follows a clean layered architecture:

```
┌─────────────────┐
│   Controller    │  REST API endpoints
├─────────────────┤
│    Service      │  Business logic, validation, deduplication
├─────────────────┤
│   Repository    │  Data access (Spring Data JPA)
├─────────────────┤
│     Domain      │  Entity models
└─────────────────┘
```

### Components

1. **Controller Layer** (`com.factory.events.controller`)
   - `EventController`: REST endpoints for batch ingestion and statistics

2. **Service Layer** (`com.factory.events.service`)
   - `EventService`: Core business logic for event processing
   - `EventValidationService`: Validation rules enforcement

3. **Repository Layer** (`com.factory.events.repository`)
   - `EventRepository`: Spring Data JPA repository with custom queries

4. **Domain Layer** (`com.factory.events.domain`)
   - `Event`: JPA entity with database constraints

5. **DTO Layer** (`com.factory.events.dto`)
   - Request/Response DTOs for API communication

## Data Model

### Event Entity

```java
Event {
    eventId: String (unique, indexed)
    eventTime: Instant (indexed with machineId)
    receivedTime: Instant (set by backend)
    machineId: String
    durationMs: Long
    defectCount: Integer (-1 means UNKNOWN)
    factoryId: String
    lineId: String
}
```

### Database Schema

- **Table**: `events`
- **Unique Constraint**: `eventId` (prevents duplicate eventIds)
- **Indexes**:
  - `idx_event_id`: Fast lookup by eventId
  - `idx_machine_time`: Optimized queries for machine stats
  - `idx_factory_line`: Optimized queries for top defect lines

## Deduplication Logic

The system implements intelligent deduplication based on `eventId`:

1. **Identical Duplicate**: Same `eventId` + identical payload → **Deduped** (ignored)
   - Payload comparison excludes `eventId` and `receivedTime`
   - Uses `Event.hasSamePayload()` method

2. **Different Payload**:
   - **Newer `receivedTime`**: Update existing event
   - **Older `receivedTime`**: Ignore (deduped)

### Thread-Safety

Deduplication is thread-safe through:
- **Database unique constraint** on `eventId` prevents race conditions
- **Transactional processing** ensures ACID properties
- **No in-memory locks** - relies on database-level guarantees

## Thread-Safety Strategy

### Approach

1. **Database Constraints**: Unique constraint on `eventId` prevents duplicate inserts
2. **Transactions**: `@Transactional` ensures atomic operations
3. **Repository Thread-Safety**: Spring Data JPA repositories are thread-safe
4. **No Shared State**: Service layer is stateless

### Concurrency Handling

- Multiple concurrent batch requests are handled safely
- Database handles conflict resolution via unique constraints
- Each event is processed atomically within a transaction

## Performance Approach

### Optimizations

1. **Batch Processing**: Events processed in single transaction per batch
2. **Database Indexes**: Strategic indexes on frequently queried fields
3. **JPA Batch Size**: Configured for efficient bulk operations
4. **Query Optimization**: Custom JPQL queries with proper WHERE clauses

### Performance Targets

- **1000-event batch**: Process in < 1 second on typical laptop
- **Concurrent requests**: Handle multiple parallel batches safely

## Validation Rules

1. **durationMs**:
   - Must be >= 0
   - Must be <= 6 hours (21,600,000 ms)

2. **eventTime**:
   - Cannot be more than 15 minutes in the future

3. **Required Fields**: All fields are required (validated via `@NotNull`/`@NotBlank`)

## API Endpoints

### POST /events/batch

Batch ingestion endpoint.

**Request**: JSON array of events
```json
[
  {
    "eventId": "event-123",
    "eventTime": "2024-01-15T10:30:00Z",
    "machineId": "machine-1",
    "durationMs": 5000,
    "defectCount": 2,
    "factoryId": "factory-1",
    "lineId": "line-A"
  }
]
```

**Response**:
```json
{
  "accepted": 950,
  "deduped": 30,
  "updated": 15,
  "rejected": 5,
  "rejectedEvents": [
    {
      "eventId": "event-999",
      "reason": "durationMs must be <= 6 hours"
    }
  ]
}
```

### GET /stats

Machine statistics endpoint.

**Parameters**:
- `machineId` (required): Machine identifier
- `start` (required): Start time, inclusive (ISO-8601)
- `end` (required): End time, exclusive (ISO-8601)

**Response**:
```json
{
  "eventsCount": 150,
  "defectsCount": 45,
  "avgDefectRate": 1.5,
  "status": "Healthy"
}
```

**Status Logic**:
- `"Healthy"`: avgDefectRate < 2.0
- `"Warning"`: avgDefectRate >= 2.0

**Note**: Events with `defectCount = -1` are excluded from defect calculations.

### GET /stats/top-defect-lines

Top defect lines by factory.

**Parameters**:
- `factoryId` (required): Factory identifier
- `from` (required): Start time, inclusive (ISO-8601)
- `to` (required): End time, exclusive (ISO-8601)
- `limit` (optional): Maximum results (default: 10)

**Response**:
```json
[
  {
    "lineId": "line-A",
    "totalDefects": 120,
    "eventCount": 500,
    "defectsPercent": 24.0
  }
]
```

## Assumptions & Tradeoffs

### Assumptions

1. **Time Windows**: `eventTime` is used for query windows, not `receivedTime`
2. **UNKNOWN Defects**: `defectCount = -1` means UNKNOWN and is excluded from calculations
3. **Time Precision**: All times are in UTC (Instant)
4. **Batch Size**: Typical batches are 100s-1000s of events

### Tradeoffs

1. **Deduplication**: Uses database unique constraint instead of in-memory cache
   - **Pros**: Thread-safe, persistent, handles restarts
   - **Cons**: Slightly slower than in-memory (acceptable for correctness)

2. **Transaction Scope**: Entire batch in one transaction
   - **Pros**: Atomicity, consistency
   - **Cons**: Longer lock time for large batches (mitigated by batch size limits)

3. **Embedded Database**: Uses H2 for simplicity
   - **Pros**: Easy setup, no external dependencies
   - **Cons**: Not production-ready (should use PostgreSQL in production)

## Setup & Run Instructions

### Prerequisites

- Java 17 or higher
- Maven 3.6+

### Local Development

1. **Clone and navigate to project**:
   ```bash
   cd buyogo_01
   ```

2. **Build the project**:
   ```bash
   mvn clean install
   ```

3. **Run the application**:
   ```bash
   mvn spring-boot:run
   ```

4. **Access H2 Console** (optional):
   - URL: http://localhost:8080/h2-console
   - JDBC URL: `jdbc:h2:mem:eventsdb`
   - Username: `sa`
   - Password: (empty)

### Running Tests

```bash
mvn test
```

### Example API Calls

**Batch Ingestion**:
```bash
curl -X POST http://localhost:8080/events/batch \
  -H "Content-Type: application/json" \
  -d '[{
    "eventId": "test-1",
    "eventTime": "2024-01-15T10:30:00Z",
    "machineId": "machine-1",
    "durationMs": 5000,
    "defectCount": 2,
    "factoryId": "factory-1",
    "lineId": "line-A"
  }]'
```

**Get Stats**:
```bash
curl "http://localhost:8080/stats?machineId=machine-1&start=2024-01-15T00:00:00Z&end=2024-01-16T00:00:00Z"
```

**Top Defect Lines**:
```bash
curl "http://localhost:8080/stats/top-defect-lines?factoryId=factory-1&from=2024-01-15T00:00:00Z&to=2024-01-16T00:00:00Z&limit=5"
```

## What to Improve with More Time

### Production Readiness

1. **Database**: Replace H2 with PostgreSQL
   - Use Docker Compose for local development
   - Configure connection pooling

2. **Monitoring & Observability**:
   - Add metrics (Micrometer/Prometheus)
   - Request/response logging
   - Performance monitoring

3. **Error Handling**:
   - Global exception handler
   - Structured error responses
   - Retry mechanisms for transient failures

4. **API Documentation**:
   - OpenAPI/Swagger documentation
   - API versioning

5. **Performance**:
   - Connection pooling tuning
   - Batch insert optimization (JDBC batching)
   - Query result caching for frequently accessed stats

6. **Security**:
   - Authentication/Authorization
   - Rate limiting
   - Input sanitization

7. **Testing**:
   - Load testing
   - Integration tests with real database
   - Contract testing

8. **Deployment**:
   - Docker containerization
   - Kubernetes manifests
   - CI/CD pipeline

### Code Improvements

1. **Pagination**: Add pagination to stats endpoints for large result sets
2. **Async Processing**: Consider async processing for very large batches
3. **Event Sourcing**: Consider event sourcing for audit trail
4. **Caching**: Add caching layer for frequently queried statistics

## Project Structure

```
src/
├── main/
│   ├── java/com/factory/events/
│   │   ├── controller/       # REST controllers
│   │   ├── service/          # Business logic
│   │   ├── repository/       # Data access
│   │   ├── domain/           # Entities
│   │   ├── dto/              # Data transfer objects
│   │   └── exception/        # Custom exceptions
│   └── resources/
│       └── application.yml    # Configuration
└── test/
    ├── java/                 # Test classes
    └── resources/
        └── application-test.yml
```

## License

Internal use only.

