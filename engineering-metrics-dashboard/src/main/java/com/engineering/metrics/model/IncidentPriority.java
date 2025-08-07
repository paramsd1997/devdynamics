package com.engineering.metrics.model;

/**
 * Enum representing the priority level of an incident
 */
public enum IncidentPriority {
    P1("P1"),
    P2("P2"),
    P3("P3"),
    P4("P4"),
    P5("P5");

    private final String value;

    IncidentPriority(String value) {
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
    public static IncidentPriority fromString(String value) {
        if (value == null) {
            return null;
        }
        
        for (IncidentPriority priority : IncidentPriority.values()) {
            if (priority.value.equalsIgnoreCase(value)) {
                return priority;
            }
        }
        
        throw new IllegalArgumentException("Unknown incident priority: " + value);
    }

    /**
     * Get the numeric priority level
     * @return priority level as integer (1-5)
     */
    public int getLevel() {
        return Integer.parseInt(value.substring(1));
    }

    /**
     * Check if this is a high priority incident (P1 or P2)
     * @return true if high priority
     */
    public boolean isHighPriority() {
        return this == P1 || this == P2;
    }

    /**
     * Check if this is a critical priority incident (P1)
     * @return true if critical priority
     */
    public boolean isCritical() {
        return this == P1;
    }
}
