package com.engineering.metrics.service;

import com.engineering.metrics.model.*;
import com.engineering.metrics.repository.DeploymentRepository;
import com.engineering.metrics.repository.IncidentRepository;
import com.engineering.metrics.repository.MetricsCacheRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.Collections;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class MetricsServiceTest {

    @Mock
    private DeploymentRepository deploymentRepository;

    @Mock
    private IncidentRepository incidentRepository;

    @Mock
    private MetricsCacheRepository cacheRepository;

    @InjectMocks
    private MetricsService metricsService;

    private LocalDateTime startDate;
    private LocalDateTime endDate;

    @BeforeEach
    void setUp() {
        startDate = LocalDateTime.of(2024, 1, 1, 0, 0);
        endDate = LocalDateTime.of(2024, 1, 31, 23, 59);
        
        // Set cache TTL for testing
        ReflectionTestUtils.setField(metricsService, "cacheTtlMinutes", 30);
    }

    @Test
    void calculateChangeFailureRate_WithValidData_ReturnsCorrectRate() {
        // Given
        long totalDeployments = 10;
        long totalIncidents = 3;
        String timeRange = "30d";

        when(cacheRepository.findValidCachedMetric(any(), any(), any(), any()))
            .thenReturn(Optional.empty());
        when(deploymentRepository.countByDateRange(startDate, endDate))
            .thenReturn(totalDeployments);
        when(incidentRepository.countByDateRange(startDate, endDate))
            .thenReturn(totalIncidents);

        // When
        BigDecimal cfr = metricsService.calculateChangeFailureRate(startDate, endDate, timeRange);

        // Then
        assertEquals(new BigDecimal("0.3000"), cfr);
        verify(cacheRepository).save(any(MetricsCache.class));
    }

    @Test
    void calculateChangeFailureRate_WithZeroDeployments_ReturnsZero() {
        // Given
        long totalDeployments = 0;
        long totalIncidents = 5;
        String timeRange = "30d";

        when(cacheRepository.findValidCachedMetric(any(), any(), any(), any()))
            .thenReturn(Optional.empty());
        when(deploymentRepository.countByDateRange(startDate, endDate))
            .thenReturn(totalDeployments);
        when(incidentRepository.countByDateRange(startDate, endDate))
            .thenReturn(totalIncidents);

        // When
        BigDecimal cfr = metricsService.calculateChangeFailureRate(startDate, endDate, timeRange);

        // Then
        assertEquals(BigDecimal.ZERO, cfr);
    }

    @Test
    void calculateChangeFailureRate_WithCachedValue_ReturnsCachedResult() {
        // Given
        String timeRange = "30d";
        BigDecimal cachedValue = new BigDecimal("0.2500");
        MetricsCache cachedMetric = new MetricsCache();
        cachedMetric.setValue(cachedValue);

        when(cacheRepository.findValidCachedMetric(
            MetricType.CFR, timeRange, startDate.toLocalDate(), endDate.toLocalDate()))
            .thenReturn(Optional.of(cachedMetric));

        // When
        BigDecimal cfr = metricsService.calculateChangeFailureRate(startDate, endDate, timeRange);

        // Then
        assertEquals(cachedValue, cfr);
        verify(deploymentRepository, never()).countByDateRange(any(), any());
        verify(incidentRepository, never()).countByDateRange(any(), any());
    }

    @Test
    void calculateMeanTimeToRecovery_WithResolvedIncidents_ReturnsCorrectMTTR() {
        // Given
        String timeRange = "30d";
        
        // Create test incidents with resolution times
        Incident incident1 = createResolvedIncident("INC-001", 
            LocalDateTime.of(2024, 1, 15, 10, 0),
            LocalDateTime.of(2024, 1, 15, 12, 0)); // 2 hours
        
        Incident incident2 = createResolvedIncident("INC-002",
            LocalDateTime.of(2024, 1, 16, 14, 0),
            LocalDateTime.of(2024, 1, 16, 18, 0)); // 4 hours

        when(cacheRepository.findValidCachedMetric(any(), any(), any(), any()))
            .thenReturn(Optional.empty());
        when(incidentRepository.findIncidentsForMTTRCalculation(startDate, endDate))
            .thenReturn(Arrays.asList(incident1, incident2));

        // When
        BigDecimal mttr = metricsService.calculateMeanTimeToRecovery(startDate, endDate, timeRange);

        // Then
        assertEquals(new BigDecimal("3.00"), mttr); // Average of 2 and 4 hours
        verify(cacheRepository).save(any(MetricsCache.class));
    }

    @Test
    void calculateMeanTimeToRecovery_WithNoResolvedIncidents_ReturnsZero() {
        // Given
        String timeRange = "30d";

        when(cacheRepository.findValidCachedMetric(any(), any(), any(), any()))
            .thenReturn(Optional.empty());
        when(incidentRepository.findIncidentsForMTTRCalculation(startDate, endDate))
            .thenReturn(Collections.emptyList());

        // When
        BigDecimal mttr = metricsService.calculateMeanTimeToRecovery(startDate, endDate, timeRange);

        // Then
        assertEquals(BigDecimal.ZERO, mttr);
    }

    @Test
    void getDetailedMetrics_ReturnsCompleteMetricsDetails() {
        // Given
        String timeRange = "30d";
        
        // Mock CFR calculation
        when(cacheRepository.findValidCachedMetric(eq(MetricType.CFR), any(), any(), any()))
            .thenReturn(Optional.empty());
        when(deploymentRepository.countByDateRange(startDate, endDate)).thenReturn(10L);
        when(incidentRepository.countByDateRange(startDate, endDate)).thenReturn(2L);
        
        // Mock MTTR calculation
        when(cacheRepository.findValidCachedMetric(eq(MetricType.MTTR), any(), any(), any()))
            .thenReturn(Optional.empty());
        when(incidentRepository.findIncidentsForMTTRCalculation(startDate, endDate))
            .thenReturn(Arrays.asList(createResolvedIncident("INC-001", 
                LocalDateTime.of(2024, 1, 15, 10, 0),
                LocalDateTime.of(2024, 1, 15, 13, 0)))); // 3 hours
        
        // Mock additional statistics
        when(deploymentRepository.countByDateRangeAndStatus(startDate, endDate, DeploymentStatus.SUCCESS))
            .thenReturn(8L);
        when(incidentRepository.countResolvedByDateRange(startDate, endDate))
            .thenReturn(1L);

        // When
        MetricsService.MetricsDetails details = metricsService.getDetailedMetrics(startDate, endDate, timeRange);

        // Then
        assertNotNull(details);
        assertEquals(new BigDecimal("0.2000"), details.getChangeFailureRate());
        assertEquals(new BigDecimal("3.00"), details.getMeanTimeToRecovery());
        assertEquals(10L, details.getTotalDeployments());
        assertEquals(8L, details.getSuccessfulDeployments());
        assertEquals(2L, details.getFailedDeployments());
        assertEquals(2L, details.getTotalIncidents());
        assertEquals(1L, details.getResolvedIncidents());
        assertEquals(1L, details.getActiveIncidents());
    }

    @Test
    void clearExpiredCache_CallsRepositoryMethod() {
        // Given
        int expectedDeletedCount = 5;
        when(cacheRepository.deleteExpiredEntries()).thenReturn(expectedDeletedCount);

        // When
        int actualDeletedCount = metricsService.clearExpiredCache();

        // Then
        assertEquals(expectedDeletedCount, actualDeletedCount);
        verify(cacheRepository).deleteExpiredEntries();
    }

    @Test
    void getCacheStatistics_ReturnsCorrectStatistics() {
        // Given
        Object[] mockStats = {15L, 10L, 5L}; // total, valid, expired
        when(cacheRepository.getCacheStatistics()).thenReturn(mockStats);

        // When
        MetricsService.CacheStatistics stats = metricsService.getCacheStatistics();

        // Then
        assertNotNull(stats);
        assertEquals(15L, stats.getTotalEntries());
        assertEquals(10L, stats.getValidEntries());
        assertEquals(5L, stats.getExpiredEntries());
    }

    @Test
    void getCacheStatistics_WithNullStats_ReturnsZeroStatistics() {
        // Given
        when(cacheRepository.getCacheStatistics()).thenReturn(null);

        // When
        MetricsService.CacheStatistics stats = metricsService.getCacheStatistics();

        // Then
        assertNotNull(stats);
        assertEquals(0L, stats.getTotalEntries());
        assertEquals(0L, stats.getValidEntries());
        assertEquals(0L, stats.getExpiredEntries());
    }

    private Incident createResolvedIncident(String incidentId, LocalDateTime createdAt, LocalDateTime resolvedAt) {
        Incident incident = new Incident();
        incident.setIncidentId(incidentId);
        incident.setTitle("Test Incident");
        incident.setStatus(IncidentStatus.RESOLVED);
        incident.setCreatedAt(createdAt);
        incident.setResolvedAt(resolvedAt);
        return incident;
    }
}
