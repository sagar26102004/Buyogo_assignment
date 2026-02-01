package com.factory.events.repository;

import com.factory.events.domain.Event;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

/**
 * Repository for Event entities.
 * 
 * Thread-safety: Spring Data JPA repositories are thread-safe.
 * Database transactions ensure ACID properties.
 */
@Repository
public interface EventRepository extends JpaRepository<Event, Long> {

    /**
     * Find event by eventId.
     * Used for deduplication checks.
     */
    Optional<Event> findByEventId(String eventId);

    /**
     * Count events for a machine within a time window (eventTime based).
     * start is inclusive, end is exclusive.
     */
    @Query("SELECT COUNT(e) FROM Event e WHERE e.machineId = :machineId " +
           "AND e.eventTime >= :start AND e.eventTime < :end")
    long countByMachineIdAndEventTimeRange(@Param("machineId") String machineId,
                                           @Param("start") Instant start,
                                           @Param("end") Instant end);

    /**
     * Sum defects for a machine within a time window, excluding defectCount = -1.
     * start is inclusive, end is exclusive.
     */
    @Query("SELECT COALESCE(SUM(e.defectCount), 0) FROM Event e " +
           "WHERE e.machineId = :machineId " +
           "AND e.eventTime >= :start AND e.eventTime < :end " +
           "AND e.defectCount >= 0")
    long sumDefectsByMachineIdAndEventTimeRange(@Param("machineId") String machineId,
                                                @Param("start") Instant start,
                                                @Param("end") Instant end);

    /**
     * Get top defect lines for a factory within a time window.
     * Returns aggregated data: lineId, totalDefects, eventCount.
     * start is inclusive, end is exclusive.
     * Excludes events where defectCount = -1 from defect calculations.
     */
    @Query("SELECT e.lineId, " +
           "COALESCE(SUM(CASE WHEN e.defectCount >= 0 THEN e.defectCount ELSE 0 END), 0) as totalDefects, " +
           "COUNT(e) as eventCount " +
           "FROM Event e " +
           "WHERE e.factoryId = :factoryId " +
           "AND e.eventTime >= :start AND e.eventTime < :end " +
           "GROUP BY e.lineId " +
           "ORDER BY totalDefects DESC")
    List<Object[]> findTopDefectLinesByFactoryAndTimeRange(@Param("factoryId") String factoryId,
                                                            @Param("start") Instant start,
                                                            @Param("end") Instant end);
}

