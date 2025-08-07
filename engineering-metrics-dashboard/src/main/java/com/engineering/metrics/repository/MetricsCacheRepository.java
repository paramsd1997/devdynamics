package com.engineering.metrics.repository;

import com.engineering.metrics.model.MetricsCache;
import com.engineering.metrics.model.MetricType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * Repository for MetricsCache entities
 */
@Repository
public interface MetricsCacheRepository extends JpaRepository<MetricsCache, Long> {

    /**
     * Find cached metric by type, time range, and date range
     */
    @Query("SELECT mc FROM MetricsCache mc WHERE " +
           "mc.metricType = :metricType AND " +
           "mc.timeRange = :timeRange AND " +
           "mc.startDate = :startDate AND " +
           "mc.endDate = :endDate AND " +
           "mc.expiresAt > CURRENT_TIMESTAMP")
    Optional<MetricsCache> findValidCachedMetric(@Param("metricType") MetricType metricType,
                                               @Param("timeRange") String timeRange,
                                               @Param("startDate") LocalDate startDate,
                                               @Param("endDate") LocalDate endDate);

    /**
     * Find all valid (non-expired) cache entries
     */
    @Query("SELECT mc FROM MetricsCache mc WHERE mc.expiresAt > CURRENT_TIMESTAMP ORDER BY mc.calculatedAt DESC")
    List<MetricsCache> findAllValidEntries();

    /**
     * Find all expired cache entries
     */
    @Query("SELECT mc FROM MetricsCache mc WHERE mc.expiresAt <= CURRENT_TIMESTAMP ORDER BY mc.calculatedAt DESC")
    List<MetricsCache> findAllExpiredEntries();

    /**
     * Delete expired cache entries
     */
    @Modifying
    @Query("DELETE FROM MetricsCache mc WHERE mc.expiresAt <= CURRENT_TIMESTAMP")
    int deleteExpiredEntries();

    /**
     * Delete cache entries older than specified date
     */
    @Modifying
    @Query("DELETE FROM MetricsCache mc WHERE mc.calculatedAt < :cutoffDate")
    int deleteEntriesOlderThan(@Param("cutoffDate") LocalDateTime cutoffDate);

    /**
     * Find cache entries by metric type
     */
    @Query("SELECT mc FROM MetricsCache mc WHERE mc.metricType = :metricType AND mc.expiresAt > CURRENT_TIMESTAMP ORDER BY mc.calculatedAt DESC")
    List<MetricsCache> findByMetricType(@Param("metricType") MetricType metricType);

    /**
     * Find cache entries by time range
     */
    @Query("SELECT mc FROM MetricsCache mc WHERE mc.timeRange = :timeRange AND mc.expiresAt > CURRENT_TIMESTAMP ORDER BY mc.calculatedAt DESC")
    List<MetricsCache> findByTimeRange(@Param("timeRange") String timeRange);

    /**
     * Check if a valid cache entry exists for the given parameters
     */
    @Query("SELECT COUNT(mc) > 0 FROM MetricsCache mc WHERE " +
           "mc.metricType = :metricType AND " +
           "mc.timeRange = :timeRange AND " +
           "mc.startDate = :startDate AND " +
           "mc.endDate = :endDate AND " +
           "mc.expiresAt > CURRENT_TIMESTAMP")
    boolean existsValidCachedMetric(@Param("metricType") MetricType metricType,
                                  @Param("timeRange") String timeRange,
                                  @Param("startDate") LocalDate startDate,
                                  @Param("endDate") LocalDate endDate);

    /**
     * Get cache statistics
     */
    @Query("SELECT " +
           "COUNT(mc) as totalEntries, " +
           "SUM(CASE WHEN mc.expiresAt > CURRENT_TIMESTAMP THEN 1 ELSE 0 END) as validEntries, " +
           "SUM(CASE WHEN mc.expiresAt <= CURRENT_TIMESTAMP THEN 1 ELSE 0 END) as expiredEntries " +
           "FROM MetricsCache mc")
    Object[] getCacheStatistics();

    /**
     * Find recent cache entries (last 24 hours)
     */
    @Query("SELECT mc FROM MetricsCache mc WHERE mc.calculatedAt >= :since ORDER BY mc.calculatedAt DESC")
    List<MetricsCache> findRecentEntries(@Param("since") LocalDateTime since);

    /**
     * Delete specific cache entry by parameters
     */
    @Modifying
    @Query("DELETE FROM MetricsCache mc WHERE " +
           "mc.metricType = :metricType AND " +
           "mc.timeRange = :timeRange AND " +
           "mc.startDate = :startDate AND " +
           "mc.endDate = :endDate")
    int deleteCachedMetric(@Param("metricType") MetricType metricType,
                          @Param("timeRange") String timeRange,
                          @Param("startDate") LocalDate startDate,
                          @Param("endDate") LocalDate endDate);
}
