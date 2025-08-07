package com.engineering.metrics.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDateTime;
import java.time.Duration;

/**
 * Entity representing an incident from PagerDuty
 */
@Entity
@Table(name = "incidents")
public class Incident {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "incident_id", unique = true, nullable = false)
    @NotBlank
    private String incidentId;

    @Column(name = "incident_number")
    private Integer incidentNumber;

    @Column(name = "title", nullable = false, length = 500)
    @NotBlank
    private String title;

    @Column(name = "description", columnDefinition = "TEXT")
    private String description;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false)
    @NotNull
    private IncidentStatus status;

    @Convert(converter = IncidentUrgencyConverter.class)
    @Column(name = "urgency")
    private IncidentUrgency urgency;

    @Convert(converter = IncidentPriorityConverter.class)
    @Column(name = "priority")
    private IncidentPriority priority;

    @Column(name = "created_at", nullable = false)
    @NotNull
    private LocalDateTime createdAt;

    @Column(name = "acknowledged_at")
    private LocalDateTime acknowledgedAt;

    @Column(name = "resolved_at")
    private LocalDateTime resolvedAt;

    @Column(name = "service_id")
    private String serviceId;

    @Column(name = "service_name")
    private String serviceName;

    @Column(name = "escalation_policy_id")
    private String escalationPolicyId;

    @Column(name = "escalation_policy_name")
    private String escalationPolicyName;

    @Column(name = "assigned_to_user_id")
    private String assignedToUserId;

    @Column(name = "assigned_to_user_name")
    private String assignedToUserName;

    @Column(name = "pagerduty_url", length = 500)
    private String pagerdutyUrl;

    @Column(name = "last_status_change_at")
    private LocalDateTime lastStatusChangeAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    // Constructors
    public Incident() {
        this.updatedAt = LocalDateTime.now();
    }

    public Incident(String incidentId, String title, IncidentStatus status, LocalDateTime createdAt) {
        this();
        this.incidentId = incidentId;
        this.title = title;
        this.status = status;
        this.createdAt = createdAt;
    }

    // Business Logic Methods
    
    /**
     * Calculate the time to acknowledge the incident
     * @return Duration from creation to acknowledgment, null if not acknowledged
     */
    public Duration getTimeToAcknowledge() {
        if (acknowledgedAt == null) {
            return null;
        }
        return Duration.between(createdAt, acknowledgedAt);
    }

    /**
     * Calculate the time to resolve the incident (MTTR)
     * @return Duration from creation to resolution, null if not resolved
     */
    public Duration getTimeToResolve() {
        if (resolvedAt == null) {
            return null;
        }
        return Duration.between(createdAt, resolvedAt);
    }

    /**
     * Check if the incident is currently active (not resolved)
     * @return true if incident is active
     */
    public boolean isActive() {
        return status != IncidentStatus.RESOLVED;
    }

    /**
     * Check if the incident is resolved
     * @return true if incident is resolved
     */
    public boolean isResolved() {
        return status == IncidentStatus.RESOLVED && resolvedAt != null;
    }

    // Getters and Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getIncidentId() {
        return incidentId;
    }

    public void setIncidentId(String incidentId) {
        this.incidentId = incidentId;
    }

    public Integer getIncidentNumber() {
        return incidentNumber;
    }

    public void setIncidentNumber(Integer incidentNumber) {
        this.incidentNumber = incidentNumber;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public IncidentStatus getStatus() {
        return status;
    }

    public void setStatus(IncidentStatus status) {
        this.status = status;
        this.lastStatusChangeAt = LocalDateTime.now();
    }

    public IncidentUrgency getUrgency() {
        return urgency;
    }

    public void setUrgency(IncidentUrgency urgency) {
        this.urgency = urgency;
    }

    public IncidentPriority getPriority() {
        return priority;
    }

    public void setPriority(IncidentPriority priority) {
        this.priority = priority;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public LocalDateTime getAcknowledgedAt() {
        return acknowledgedAt;
    }

    public void setAcknowledgedAt(LocalDateTime acknowledgedAt) {
        this.acknowledgedAt = acknowledgedAt;
    }

    public LocalDateTime getResolvedAt() {
        return resolvedAt;
    }

    public void setResolvedAt(LocalDateTime resolvedAt) {
        this.resolvedAt = resolvedAt;
    }

    public String getServiceId() {
        return serviceId;
    }

    public void setServiceId(String serviceId) {
        this.serviceId = serviceId;
    }

    public String getServiceName() {
        return serviceName;
    }

    public void setServiceName(String serviceName) {
        this.serviceName = serviceName;
    }

    public String getEscalationPolicyId() {
        return escalationPolicyId;
    }

    public void setEscalationPolicyId(String escalationPolicyId) {
        this.escalationPolicyId = escalationPolicyId;
    }

    public String getEscalationPolicyName() {
        return escalationPolicyName;
    }

    public void setEscalationPolicyName(String escalationPolicyName) {
        this.escalationPolicyName = escalationPolicyName;
    }

    public String getAssignedToUserId() {
        return assignedToUserId;
    }

    public void setAssignedToUserId(String assignedToUserId) {
        this.assignedToUserId = assignedToUserId;
    }

    public String getAssignedToUserName() {
        return assignedToUserName;
    }

    public void setAssignedToUserName(String assignedToUserName) {
        this.assignedToUserName = assignedToUserName;
    }

    public String getPagerdutyUrl() {
        return pagerdutyUrl;
    }

    public void setPagerdutyUrl(String pagerdutyUrl) {
        this.pagerdutyUrl = pagerdutyUrl;
    }

    public LocalDateTime getLastStatusChangeAt() {
        return lastStatusChangeAt;
    }

    public void setLastStatusChangeAt(LocalDateTime lastStatusChangeAt) {
        this.lastStatusChangeAt = lastStatusChangeAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }

    @PreUpdate
    public void preUpdate() {
        this.updatedAt = LocalDateTime.now();
    }

    @Override
    public String toString() {
        return "Incident{" +
                "id=" + id +
                ", incidentId='" + incidentId + '\'' +
                ", title='" + title + '\'' +
                ", status=" + status +
                ", urgency=" + urgency +
                ", priority=" + priority +
                ", createdAt=" + createdAt +
                ", resolvedAt=" + resolvedAt +
                '}';
    }
}
