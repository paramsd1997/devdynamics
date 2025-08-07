package com.engineering.metrics.model;

/**
 * Enum representing the urgency level of an incident
 */
public enum IncidentUrgency {
    HIGH("high"),
    LOW("low");

    private final String value;

    IncidentUrgency(String value) {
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
    public static IncidentUrgency fromString(String value) {
        if (value == null) {
            return null;
        }
        
        for (IncidentUrgency urgency : IncidentUrgency.values()) {
            if (urgency.value.equalsIgnoreCase(value)) {
                return urgency;
            }
        }
        
        throw new IllegalArgumentException("Unknown incident urgency: " + value);
    }
}
