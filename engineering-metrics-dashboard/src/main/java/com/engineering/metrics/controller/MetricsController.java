package com.engineering.metrics.controller;

import com.engineering.metrics.service.MetricsService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeParseException;
import java.util.HashMap;
import java.util.Map;

/**
 * REST Controller for Engineering Metrics API
 */
@RestController
@RequestMapping("/metrics")
@CrossOrigin(origins = "*")
public class MetricsController {

    private static final Logger logger = LoggerFactory.getLogger(MetricsController.class);

    @Autowired
    private MetricsService metricsService;

    /**
     * Get Change Failure Rate for a specific time range
     * 
     * @param range Predefined time range (7d, 30d, 90d) or custom
     * @param startDate Custom start date (required if range=custom)
     * @param endDate Custom end date (required if range=custom)
     * @return Change Failure Rate
     */
    @GetMapping("/cfr")
    public ResponseEntity<Map<String, Object>> getChangeFailureRate(
            @RequestParam(defaultValue = "30d") String range,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime endDate) {
        
        try {
            DateRange dateRange = parseDateRange(range, startDate, endDate);
            BigDecimal cfr = metricsService.calculateChangeFailureRate(dateRange.start, dateRange.end, range);
            
            Map<String, Object> response = new HashMap<>();
            response.put("metric", "Change Failure Rate");
            response.put("value", cfr);
            response.put("percentage", cfr.multiply(BigDecimal.valueOf(100)).setScale(2));
            response.put("timeRange", range);
            response.put("startDate", dateRange.start);
            response.put("endDate", dateRange.end);
            response.put("description", "Number of incidents divided by number of deployments");
            
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            logger.error("Error calculating CFR: {}", e.getMessage(), e);
            return ResponseEntity.badRequest().body(createErrorResponse("Failed to calculate Change Failure Rate", e.getMessage()));
        }
    }

    /**
     * Get Mean Time to Recovery for a specific time range
     * 
     * @param range Predefined time range (7d, 30d, 90d) or custom
     * @param startDate Custom start date (required if range=custom)
     * @param endDate Custom end date (required if range=custom)
     * @return Mean Time to Recovery in hours
     */
    @GetMapping("/mttr")
    public ResponseEntity<Map<String, Object>> getMeanTimeToRecovery(
            @RequestParam(defaultValue = "30d") String range,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime endDate) {
        
        try {
            DateRange dateRange = parseDateRange(range, startDate, endDate);
            BigDecimal mttr = metricsService.calculateMeanTimeToRecovery(dateRange.start, dateRange.end, range);
            
            Map<String, Object> response = new HashMap<>();
            response.put("metric", "Mean Time to Recovery");
            response.put("value", mttr);
            response.put("unit", "hours");
            response.put("timeRange", range);
            response.put("startDate", dateRange.start);
            response.put("endDate", dateRange.end);
            response.put("description", "Average time to resolve incidents");
            
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            logger.error("Error calculating MTTR: {}", e.getMessage(), e);
            return ResponseEntity.badRequest().body(createErrorResponse("Failed to calculate Mean Time to Recovery", e.getMessage()));
        }
    }

    /**
     * Get both metrics with detailed breakdown
     * 
     * @param range Predefined time range (7d, 30d, 90d) or custom
     * @param startDate Custom start date (required if range=custom)
     * @param endDate Custom end date (required if range=custom)
     * @return Detailed metrics including CFR, MTTR, and supporting statistics
     */
    @GetMapping("/dashboard")
    public ResponseEntity<Map<String, Object>> getDashboardMetrics(
            @RequestParam(defaultValue = "30d") String range,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime endDate) {
        
        try {
            DateRange dateRange = parseDateRange(range, startDate, endDate);
            MetricsService.MetricsDetails details = metricsService.getDetailedMetrics(dateRange.start, dateRange.end, range);
            
            Map<String, Object> response = new HashMap<>();
            
            // Main metrics
            Map<String, Object> metrics = new HashMap<>();
            metrics.put("changeFailureRate", Map.of(
                "value", details.getChangeFailureRate(),
                "percentage", details.getChangeFailureRate().multiply(BigDecimal.valueOf(100)).setScale(2),
                "description", "Incidents per deployment"
            ));
            metrics.put("meanTimeToRecovery", Map.of(
                "value", details.getMeanTimeToRecovery(),
                "unit", "hours",
                "description", "Average incident resolution time"
            ));
            
            // Supporting statistics
            Map<String, Object> deployments = new HashMap<>();
            deployments.put("total", details.getTotalDeployments());
            deployments.put("successful", details.getSuccessfulDeployments());
            deployments.put("failed", details.getFailedDeployments());
            if (details.getTotalDeployments() > 0) {
                deployments.put("successRate", 
                    BigDecimal.valueOf(details.getSuccessfulDeployments())
                        .divide(BigDecimal.valueOf(details.getTotalDeployments()), 4)
                        .multiply(BigDecimal.valueOf(100)).setScale(2));
            }
            
            Map<String, Object> incidents = new HashMap<>();
            incidents.put("total", details.getTotalIncidents());
            incidents.put("resolved", details.getResolvedIncidents());
            incidents.put("active", details.getActiveIncidents());
            
            response.put("metrics", metrics);
            response.put("deployments", deployments);
            response.put("incidents", incidents);
            response.put("timeRange", range);
            response.put("startDate", dateRange.start);
            response.put("endDate", dateRange.end);
            response.put("generatedAt", LocalDateTime.now());
            
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            logger.error("Error generating dashboard metrics: {}", e.getMessage(), e);
            return ResponseEntity.badRequest().body(createErrorResponse("Failed to generate dashboard metrics", e.getMessage()));
        }
    }

    /**
     * Get cache statistics
     */
    @GetMapping("/cache/stats")
    public ResponseEntity<Map<String, Object>> getCacheStatistics() {
        try {
            MetricsService.CacheStatistics stats = metricsService.getCacheStatistics();
            
            Map<String, Object> response = new HashMap<>();
            response.put("totalEntries", stats.getTotalEntries());
            response.put("validEntries", stats.getValidEntries());
            response.put("expiredEntries", stats.getExpiredEntries());
            response.put("hitRate", stats.getTotalEntries() > 0 ? 
                BigDecimal.valueOf(stats.getValidEntries())
                    .divide(BigDecimal.valueOf(stats.getTotalEntries()), 4)
                    .multiply(BigDecimal.valueOf(100)).setScale(2) : BigDecimal.ZERO);
            
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            logger.error("Error getting cache statistics: {}", e.getMessage(), e);
            return ResponseEntity.badRequest().body(createErrorResponse("Failed to get cache statistics", e.getMessage()));
        }
    }

    /**
     * Clear expired cache entries
     */
    @DeleteMapping("/cache/expired")
    public ResponseEntity<Map<String, Object>> clearExpiredCache() {
        try {
            int deletedCount = metricsService.clearExpiredCache();
            
            Map<String, Object> response = new HashMap<>();
            response.put("message", "Expired cache entries cleared successfully");
            response.put("deletedCount", deletedCount);
            
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            logger.error("Error clearing expired cache: {}", e.getMessage(), e);
            return ResponseEntity.badRequest().body(createErrorResponse("Failed to clear expired cache", e.getMessage()));
        }
    }

    /**
     * Health check endpoint
     */
    @GetMapping("/health")
    public ResponseEntity<Map<String, Object>> healthCheck() {
        Map<String, Object> response = new HashMap<>();
        response.put("status", "UP");
        response.put("service", "Engineering Metrics Dashboard");
        response.put("timestamp", LocalDateTime.now());
        return ResponseEntity.ok(response);
    }

    /**
     * Parse date range from parameters
     */
    private DateRange parseDateRange(String range, LocalDateTime startDate, LocalDateTime endDate) {
        if ("custom".equalsIgnoreCase(range)) {
            if (startDate == null || endDate == null) {
                throw new IllegalArgumentException("Start date and end date are required for custom range");
            }
            return new DateRange(startDate, endDate);
        }
        
        LocalDateTime end = LocalDateTime.now();
        LocalDateTime start;
        
        switch (range.toLowerCase()) {
            case "7d":
                start = end.minusDays(7);
                break;
            case "30d":
                start = end.minusDays(30);
                break;
            case "90d":
                start = end.minusDays(90);
                break;
            default:
                throw new IllegalArgumentException("Invalid time range. Use 7d, 30d, 90d, or custom");
        }
        
        return new DateRange(start, end);
    }

    /**
     * Create error response
     */
    private Map<String, Object> createErrorResponse(String message, String details) {
        Map<String, Object> error = new HashMap<>();
        error.put("error", message);
        error.put("details", details);
        error.put("timestamp", LocalDateTime.now());
        return error;
    }

    /**
     * Date range helper class
     */
    private static class DateRange {
        final LocalDateTime start;
        final LocalDateTime end;
        
        DateRange(LocalDateTime start, LocalDateTime end) {
            this.start = start;
            this.end = end;
        }
    }
}
