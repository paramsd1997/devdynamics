package com.engineering.metrics.service;

import com.engineering.metrics.model.*;
import com.engineering.metrics.repository.DeploymentRepository;
import com.engineering.metrics.repository.IncidentRepository;
import com.engineering.metrics.repository.MetricsCacheRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * Service for calculating engineering metrics
 */
@Service
@Transactional
public class MetricsService {

    private static final Logger logger = LoggerFactory.getLogger(MetricsService.class);

    @Autowired
    private DeploymentRepository deploymentRepository;

    @Autowired
    private IncidentRepository incidentRepository;

    @Autowired
    private MetricsCacheRepository cacheRepository;

    @Value("${metrics.cache.ttl-minutes:30}")
    private int cacheTtlMinutes;

    /**
     * Calculate Change Failure Rate for a given date range
     * CFR = Number of incidents / Number of deployments
     */
    public BigDecimal calculateChangeFailureRate(LocalDateTime startDate, LocalDateTime endDate, String timeRange) {
        logger.info("Calculating Change Failure Rate for period: {} to {}", startDate, endDate);

        // Check cache first
        Optional<MetricsCache> cachedResult = getCachedMetric(MetricType.CFR, timeRange, startDate.toLocalDate(), endDate.toLocalDate());
        if (cachedResult.isPresent()) {
            logger.info("Returning cached CFR value: {}", cachedResult.get().getValue());
            return cachedResult.get().getValue();
        }

        // Calculate metrics
        long totalDeployments = deploymentRepository.countByDateRange(startDate, endDate);
        long totalIncidents = incidentRepository.countByDateRange(startDate, endDate);

        BigDecimal cfr = BigDecimal.ZERO;
        if (totalDeployments > 0) {
            cfr = BigDecimal.valueOf(totalIncidents)
                    .divide(BigDecimal.valueOf(totalDeployments), 4, RoundingMode.HALF_UP);
        }

        logger.info("Calculated CFR: {} (incidents: {}, deployments: {})", cfr, totalIncidents, totalDeployments);

        // Cache the result
        cacheMetric(MetricType.CFR, timeRange, startDate.toLocalDate(), endDate.toLocalDate(), cfr);

        return cfr;
    }

    /**
     * Calculate Mean Time to Recovery for a given date range
     * MTTR = Total recovery time of incidents / Number of incidents
     */
    public BigDecimal calculateMeanTimeToRecovery(LocalDateTime startDate, LocalDateTime endDate, String timeRange) {
        logger.info("Calculating Mean Time to Recovery for period: {} to {}", startDate, endDate);

        // Check cache first
        Optional<MetricsCache> cachedResult = getCachedMetric(MetricType.MTTR, timeRange, startDate.toLocalDate(), endDate.toLocalDate());
        if (cachedResult.isPresent()) {
            logger.info("Returning cached MTTR value: {}", cachedResult.get().getValue());
            return cachedResult.get().getValue();
        }

        // Get resolved incidents in the date range
        List<Incident> resolvedIncidents = incidentRepository.findIncidentsForMTTRCalculation(startDate, endDate);

        if (resolvedIncidents.isEmpty()) {
            logger.info("No resolved incidents found for MTTR calculation");
            return BigDecimal.ZERO;
        }

        // Calculate total recovery time
        long totalRecoveryTimeSeconds = 0;
        int validIncidents = 0;

        for (Incident incident : resolvedIncidents) {
            Duration recoveryTime = incident.getTimeToResolve();
            if (recoveryTime != null) {
                totalRecoveryTimeSeconds += recoveryTime.getSeconds();
                validIncidents++;
            }
        }

        BigDecimal mttr = BigDecimal.ZERO;
        if (validIncidents > 0) {
            // Convert to hours for better readability
            double avgRecoveryTimeHours = (double) totalRecoveryTimeSeconds / validIncidents / 3600.0;
            mttr = BigDecimal.valueOf(avgRecoveryTimeHours).setScale(2, RoundingMode.HALF_UP);
        }

        logger.info("Calculated MTTR: {} hours (valid incidents: {})", mttr, validIncidents);

        // Cache the result
        cacheMetric(MetricType.MTTR, timeRange, startDate.toLocalDate(), endDate.toLocalDate(), mttr);

        return mttr;
    }

    /**
     * Get detailed metrics for a date range
     */
    public MetricsDetails getDetailedMetrics(LocalDateTime startDate, LocalDateTime endDate, String timeRange) {
        logger.info("Getting detailed metrics for period: {} to {}", startDate, endDate);

        BigDecimal cfr = calculateChangeFailureRate(startDate, endDate, timeRange);
        BigDecimal mttr = calculateMeanTimeToRecovery(startDate, endDate, timeRange);

        // Get additional statistics
        long totalDeployments = deploymentRepository.countByDateRange(startDate, endDate);
        long successfulDeployments = deploymentRepository.countByDateRangeAndStatus(startDate, endDate, DeploymentStatus.SUCCESS);
        long failedDeployments = totalDeployments - successfulDeployments;

        long totalIncidents = incidentRepository.countByDateRange(startDate, endDate);
        long resolvedIncidents = incidentRepository.countResolvedByDateRange(startDate, endDate);
        long activeIncidents = totalIncidents - resolvedIncidents;

        return new MetricsDetails(
                cfr, mttr, totalDeployments, successfulDeployments, failedDeployments,
                totalIncidents, resolvedIncidents, activeIncidents, startDate, endDate
        );
    }

    /**
     * Get cached metric if available and valid
     */
    private Optional<MetricsCache> getCachedMetric(MetricType metricType, String timeRange, LocalDate startDate, LocalDate endDate) {
        return cacheRepository.findValidCachedMetric(metricType, timeRange, startDate, endDate);
    }

    /**
     * Cache a calculated metric
     */
    private void cacheMetric(MetricType metricType, String timeRange, LocalDate startDate, LocalDate endDate, BigDecimal value) {
        try {
            LocalDateTime expiresAt = LocalDateTime.now().plusMinutes(cacheTtlMinutes);
            MetricsCache cache = new MetricsCache(metricType, timeRange, startDate, endDate, value, expiresAt);
            cacheRepository.save(cache);
            logger.debug("Cached {} metric for range {} with value {}", metricType, timeRange, value);
        } catch (Exception e) {
            logger.warn("Failed to cache metric: {}", e.getMessage());
        }
    }

    /**
     * Clear expired cache entries
     */
    @Transactional
    public int clearExpiredCache() {
        int deletedCount = cacheRepository.deleteExpiredEntries();
        logger.info("Cleared {} expired cache entries", deletedCount);
        return deletedCount;
    }

    /**
     * Get cache statistics
     */
    public CacheStatistics getCacheStatistics() {
        Object[] stats = cacheRepository.getCacheStatistics();
        if (stats != null && stats.length >= 3) {
            return new CacheStatistics(
                    ((Number) stats[0]).longValue(), // totalEntries
                    ((Number) stats[1]).longValue(), // validEntries
                    ((Number) stats[2]).longValue()  // expiredEntries
            );
        }
        return new CacheStatistics(0, 0, 0);
    }

    /**
     * Data class for detailed metrics
     */
    public static class MetricsDetails {
        private final BigDecimal changeFailureRate;
        private final BigDecimal meanTimeToRecovery;
        private final long totalDeployments;
        private final long successfulDeployments;
        private final long failedDeployments;
        private final long totalIncidents;
        private final long resolvedIncidents;
        private final long activeIncidents;
        private final LocalDateTime startDate;
        private final LocalDateTime endDate;

        public MetricsDetails(BigDecimal changeFailureRate, BigDecimal meanTimeToRecovery,
                            long totalDeployments, long successfulDeployments, long failedDeployments,
                            long totalIncidents, long resolvedIncidents, long activeIncidents,
                            LocalDateTime startDate, LocalDateTime endDate) {
            this.changeFailureRate = changeFailureRate;
            this.meanTimeToRecovery = meanTimeToRecovery;
            this.totalDeployments = totalDeployments;
            this.successfulDeployments = successfulDeployments;
            this.failedDeployments = failedDeployments;
            this.totalIncidents = totalIncidents;
            this.resolvedIncidents = resolvedIncidents;
            this.activeIncidents = activeIncidents;
            this.startDate = startDate;
            this.endDate = endDate;
        }

        // Getters
        public BigDecimal getChangeFailureRate() { return changeFailureRate; }
        public BigDecimal getMeanTimeToRecovery() { return meanTimeToRecovery; }
        public long getTotalDeployments() { return totalDeployments; }
        public long getSuccessfulDeployments() { return successfulDeployments; }
        public long getFailedDeployments() { return failedDeployments; }
        public long getTotalIncidents() { return totalIncidents; }
        public long getResolvedIncidents() { return resolvedIncidents; }
        public long getActiveIncidents() { return activeIncidents; }
        public LocalDateTime getStartDate() { return startDate; }
        public LocalDateTime getEndDate() { return endDate; }
    }

    /**
     * Data class for cache statistics
     */
    public static class CacheStatistics {
        private final long totalEntries;
        private final long validEntries;
        private final long expiredEntries;

        public CacheStatistics(long totalEntries, long validEntries, long expiredEntries) {
            this.totalEntries = totalEntries;
            this.validEntries = validEntries;
            this.expiredEntries = expiredEntries;
        }

        public long getTotalEntries() { return totalEntries; }
        public long getValidEntries() { return validEntries; }
        public long getExpiredEntries() { return expiredEntries; }
    }
}
