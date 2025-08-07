package com.engineering.metrics.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * Entity for caching calculated metrics to improve performance
 */
@Entity
@Table(name = "metrics_cache")
public class MetricsCache {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Enumerated(EnumType.STRING)
    @Column(name = "metric_type", nullable = false)
    @NotNull
    private MetricType metricType;

    @Column(name = "time_range", nullable = false)
    @NotNull
    private String timeRange;

    @Column(name = "start_date", nullable = false)
    @NotNull
    private LocalDate startDate;

    @Column(name = "end_date", nullable = false)
    @NotNull
    private LocalDate endDate;

    @Column(name = "value", nullable = false, precision = 10, scale = 4)
    @NotNull
    private BigDecimal value;

    @Column(name = "calculated_at", nullable = false)
    private LocalDateTime calculatedAt;

    @Column(name = "expires_at", nullable = false)
    @NotNull
    private LocalDateTime expiresAt;

    // Constructors
    public MetricsCache() {
        this.calculatedAt = LocalDateTime.now();
    }

    public MetricsCache(MetricType metricType, String timeRange, LocalDate startDate, 
                       LocalDate endDate, BigDecimal value, LocalDateTime expiresAt) {
        this();
        this.metricType = metricType;
        this.timeRange = timeRange;
        this.startDate = startDate;
        this.endDate = endDate;
        this.value = value;
        this.expiresAt = expiresAt;
    }

    // Business Logic Methods
    
    /**
     * Check if the cache entry is still valid (not expired)
     * @return true if cache is still valid
     */
    public boolean isValid() {
        return LocalDateTime.now().isBefore(expiresAt);
    }

    /**
     * Check if the cache entry has expired
     * @return true if cache has expired
     */
    public boolean isExpired() {
        return !isValid();
    }

    // Getters and Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public MetricType getMetricType() {
        return metricType;
    }

    public void setMetricType(MetricType metricType) {
        this.metricType = metricType;
    }

    public String getTimeRange() {
        return timeRange;
    }

    public void setTimeRange(String timeRange) {
        this.timeRange = timeRange;
    }

    public LocalDate getStartDate() {
        return startDate;
    }

    public void setStartDate(LocalDate startDate) {
        this.startDate = startDate;
    }

    public LocalDate getEndDate() {
        return endDate;
    }

    public void setEndDate(LocalDate endDate) {
        this.endDate = endDate;
    }

    public BigDecimal getValue() {
        return value;
    }

    public void setValue(BigDecimal value) {
        this.value = value;
    }

    public LocalDateTime getCalculatedAt() {
        return calculatedAt;
    }

    public void setCalculatedAt(LocalDateTime calculatedAt) {
        this.calculatedAt = calculatedAt;
    }

    public LocalDateTime getExpiresAt() {
        return expiresAt;
    }

    public void setExpiresAt(LocalDateTime expiresAt) {
        this.expiresAt = expiresAt;
    }

    @Override
    public String toString() {
        return "MetricsCache{" +
                "id=" + id +
                ", metricType=" + metricType +
                ", timeRange='" + timeRange + '\'' +
                ", startDate=" + startDate +
                ", endDate=" + endDate +
                ", value=" + value +
                ", calculatedAt=" + calculatedAt +
                ", expiresAt=" + expiresAt +
                '}';
    }
}
