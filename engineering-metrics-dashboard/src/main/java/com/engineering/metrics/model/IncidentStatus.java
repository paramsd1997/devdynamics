package com.engineering.metrics.model;

/**
 * Enum representing the status of an incident in PagerDuty
 */
public enum IncidentStatus {
    TRIGGERED("triggered"),
    ACKNOWLEDGED("acknowledged"),
    RESOLVED("resolved");

    private final String value;

    IncidentStatus(String value) {
        this.value = value;
    }

    public String getValue() {
        return value;
    }

    /**
     * Convert string value to enum
     * @param value string value from PagerDuty API
     * @return corresponding enum value
     */
    public static IncidentStatus fromString(String value) {
        if (value == null) {
            return null;
        }
        
        for (IncidentStatus status : IncidentStatus.values()) {
            if (status.value.equalsIgnoreCase(value)) {
                return status;
            }
        }
        
        throw new IllegalArgumentException("Unknown incident status: " + value);
    }

    /**
     * Check if the incident is in an active state
     * @return true if incident is triggered or acknowledged
     */
    public boolean isActive() {
        return this == TRIGGERED || this == ACKNOWLEDGED;
    }

    /**
     * Check if the incident is resolved
     * @return true if incident is resolved
     */
    public boolean isResolved() {
        return this == RESOLVED;
    }
}
