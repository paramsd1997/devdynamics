package com.engineering.metrics.repository;

import com.engineering.metrics.model.Incident;
import com.engineering.metrics.model.IncidentStatus;
import com.engineering.metrics.model.IncidentPriority;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * Repository for Incident entities
 */
@Repository
public interface IncidentRepository extends JpaRepository<Incident, Long> {

    /**
     * Find incident by incident ID
     */
    Optional<Incident> findByIncidentId(String incidentId);

    /**
     * Find incidents within a date range
     */
    @Query("SELECT i FROM Incident i WHERE i.createdAt >= :startDate AND i.createdAt <= :endDate ORDER BY i.createdAt DESC")
    List<Incident> findByDateRange(@Param("startDate") LocalDateTime startDate, 
                                 @Param("endDate") LocalDateTime endDate);

    /**
     * Find resolved incidents within a date range
     */
    @Query("SELECT i FROM Incident i WHERE i.resolvedAt >= :startDate AND i.resolvedAt <= :endDate AND i.status = 'RESOLVED' ORDER BY i.resolvedAt DESC")
    List<Incident> findResolvedByDateRange(@Param("startDate") LocalDateTime startDate, 
                                         @Param("endDate") LocalDateTime endDate);

    /**
     * Count incidents within a date range
     */
    @Query("SELECT COUNT(i) FROM Incident i WHERE i.createdAt >= :startDate AND i.createdAt <= :endDate")
    long countByDateRange(@Param("startDate") LocalDateTime startDate, 
                         @Param("endDate") LocalDateTime endDate);

    /**
     * Count resolved incidents within a date range
     */
    @Query("SELECT COUNT(i) FROM Incident i WHERE i.resolvedAt >= :startDate AND i.resolvedAt <= :endDate AND i.status = 'RESOLVED'")
    long countResolvedByDateRange(@Param("startDate") LocalDateTime startDate, 
                                 @Param("endDate") LocalDateTime endDate);

    /**
     * Find incidents by status within a date range
     */
    @Query("SELECT i FROM Incident i WHERE i.createdAt >= :startDate AND i.createdAt <= :endDate AND i.status = :status ORDER BY i.createdAt DESC")
    List<Incident> findByDateRangeAndStatus(@Param("startDate") LocalDateTime startDate, 
                                          @Param("endDate") LocalDateTime endDate,
                                          @Param("status") IncidentStatus status);

    /**
     * Find incidents by priority within a date range
     */
    @Query("SELECT i FROM Incident i WHERE i.createdAt >= :startDate AND i.createdAt <= :endDate AND i.priority = :priority ORDER BY i.createdAt DESC")
    List<Incident> findByDateRangeAndPriority(@Param("startDate") LocalDateTime startDate, 
                                            @Param("endDate") LocalDateTime endDate,
                                            @Param("priority") IncidentPriority priority);

    /**
     * Find incidents by service within a date range
     */
    @Query("SELECT i FROM Incident i WHERE i.createdAt >= :startDate AND i.createdAt <= :endDate AND i.serviceName = :serviceName ORDER BY i.createdAt DESC")
    List<Incident> findByDateRangeAndService(@Param("startDate") LocalDateTime startDate, 
                                           @Param("endDate") LocalDateTime endDate,
                                           @Param("serviceName") String serviceName);

    /**
     * Find active (unresolved) incidents
     */
    @Query("SELECT i FROM Incident i WHERE i.status != 'RESOLVED' ORDER BY i.createdAt DESC")
    List<Incident> findActiveIncidents();

    /**
     * Find incidents that were resolved within a specific time window after creation
     */
    @Query("SELECT i FROM Incident i WHERE " +
           "i.createdAt >= :startDate AND i.createdAt <= :endDate AND " +
           "i.status = 'RESOLVED' AND i.resolvedAt IS NOT NULL " +
           "ORDER BY i.createdAt DESC")
    List<Incident> findIncidentsForMTTRCalculation(@Param("startDate") LocalDateTime startDate, 
                                                  @Param("endDate") LocalDateTime endDate);

    /**
     * Get resolved incidents for manual calculation of resolution times
     */
    @Query("SELECT i FROM Incident i " +
           "WHERE i.resolvedAt >= :startDate AND i.resolvedAt <= :endDate AND i.status = 'RESOLVED' AND i.resolvedAt IS NOT NULL")
    List<Incident> getResolvedIncidentsForCalculation(@Param("startDate") LocalDateTime startDate, 
                                                     @Param("endDate") LocalDateTime endDate);

    /**
     * Get incident statistics for a date range
     */
    @Query("SELECT " +
           "COUNT(i) as totalIncidents, " +
           "SUM(CASE WHEN i.status = 'RESOLVED' THEN 1 ELSE 0 END) as resolvedIncidents, " +
           "SUM(CASE WHEN i.status = 'TRIGGERED' THEN 1 ELSE 0 END) as triggeredIncidents, " +
           "SUM(CASE WHEN i.status = 'ACKNOWLEDGED' THEN 1 ELSE 0 END) as acknowledgedIncidents, " +
           "SUM(CASE WHEN i.priority IN ('P1', 'P2') THEN 1 ELSE 0 END) as highPriorityIncidents " +
           "FROM Incident i " +
           "WHERE i.createdAt >= :startDate AND i.createdAt <= :endDate")
    Object[] getIncidentStatistics(@Param("startDate") LocalDateTime startDate, 
                                 @Param("endDate") LocalDateTime endDate);

    /**
     * Check if incident exists by incident ID
     */
    boolean existsByIncidentId(String incidentId);

    /**
     * Find incidents by multiple service names
     */
    @Query("SELECT i FROM Incident i WHERE i.serviceName IN :serviceNames AND i.createdAt >= :startDate AND i.createdAt <= :endDate ORDER BY i.createdAt DESC")
    List<Incident> findByServiceNamesAndDateRange(@Param("serviceNames") List<String> serviceNames,
                                                @Param("startDate") LocalDateTime startDate, 
                                                @Param("endDate") LocalDateTime endDate);
}
