package com.engineering.metrics.repository;

import com.engineering.metrics.model.Deployment;
import com.engineering.metrics.model.DeploymentStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * Repository for Deployment entities
 */
@Repository
public interface DeploymentRepository extends JpaRepository<Deployment, Long> {

    /**
     * Find deployment by deployment ID
     */
    Optional<Deployment> findByDeploymentId(String deploymentId);

    /**
     * Find deployments within a date range
     */
    @Query("SELECT d FROM Deployment d WHERE d.startedAt >= :startDate AND d.startedAt <= :endDate ORDER BY d.startedAt DESC")
    List<Deployment> findByDateRange(@Param("startDate") LocalDateTime startDate, 
                                   @Param("endDate") LocalDateTime endDate);

    /**
     * Count deployments within a date range
     */
    @Query("SELECT COUNT(d) FROM Deployment d WHERE d.startedAt >= :startDate AND d.startedAt <= :endDate")
    long countByDateRange(@Param("startDate") LocalDateTime startDate, 
                         @Param("endDate") LocalDateTime endDate);

    /**
     * Count deployments by status within a date range
     */
    @Query("SELECT COUNT(d) FROM Deployment d WHERE d.startedAt >= :startDate AND d.startedAt <= :endDate AND d.status = :status")
    long countByDateRangeAndStatus(@Param("startDate") LocalDateTime startDate, 
                                  @Param("endDate") LocalDateTime endDate,
                                  @Param("status") DeploymentStatus status);

    /**
     * Find deployments by job name within a date range
     */
    @Query("SELECT d FROM Deployment d WHERE d.jobName = :jobName AND d.startedAt >= :startDate AND d.startedAt <= :endDate ORDER BY d.startedAt DESC")
    List<Deployment> findByJobNameAndDateRange(@Param("jobName") String jobName,
                                             @Param("startDate") LocalDateTime startDate, 
                                             @Param("endDate") LocalDateTime endDate);

    /**
     * Find failed deployments within a date range
     */
    @Query("SELECT d FROM Deployment d WHERE d.startedAt >= :startDate AND d.startedAt <= :endDate AND d.status IN ('FAILURE', 'UNSTABLE', 'ABORTED') ORDER BY d.startedAt DESC")
    List<Deployment> findFailedDeploymentsByDateRange(@Param("startDate") LocalDateTime startDate, 
                                                     @Param("endDate") LocalDateTime endDate);

    /**
     * Find successful deployments within a date range
     */
    @Query("SELECT d FROM Deployment d WHERE d.startedAt >= :startDate AND d.startedAt <= :endDate AND d.status = 'SUCCESS' ORDER BY d.startedAt DESC")
    List<Deployment> findSuccessfulDeploymentsByDateRange(@Param("startDate") LocalDateTime startDate, 
                                                         @Param("endDate") LocalDateTime endDate);

    /**
     * Find deployments by multiple job names within a date range
     */
    @Query("SELECT d FROM Deployment d WHERE d.jobName IN :jobNames AND d.startedAt >= :startDate AND d.startedAt <= :endDate ORDER BY d.startedAt DESC")
    List<Deployment> findByJobNamesAndDateRange(@Param("jobNames") List<String> jobNames,
                                              @Param("startDate") LocalDateTime startDate, 
                                              @Param("endDate") LocalDateTime endDate);

    /**
     * Get deployment statistics for a date range
     */
    @Query("SELECT " +
           "COUNT(d) as totalDeployments, " +
           "SUM(CASE WHEN d.status = 'SUCCESS' THEN 1 ELSE 0 END) as successfulDeployments, " +
           "SUM(CASE WHEN d.status IN ('FAILURE', 'UNSTABLE', 'ABORTED') THEN 1 ELSE 0 END) as failedDeployments, " +
           "AVG(d.durationSeconds) as avgDurationSeconds " +
           "FROM Deployment d " +
           "WHERE d.startedAt >= :startDate AND d.startedAt <= :endDate")
    Object[] getDeploymentStatistics(@Param("startDate") LocalDateTime startDate, 
                                   @Param("endDate") LocalDateTime endDate);

    /**
     * Find latest deployment for each job
     */
    @Query("SELECT d FROM Deployment d WHERE d.id IN " +
           "(SELECT MAX(d2.id) FROM Deployment d2 GROUP BY d2.jobName) " +
           "ORDER BY d.startedAt DESC")
    List<Deployment> findLatestDeploymentPerJob();

    /**
     * Check if deployment exists by deployment ID
     */
    boolean existsByDeploymentId(String deploymentId);
}
