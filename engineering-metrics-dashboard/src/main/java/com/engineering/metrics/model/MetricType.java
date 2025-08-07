package com.engineering.metrics.model;

/**
 * Enum representing the types of metrics we calculate
 */
public enum MetricType {
    CFR("Change Failure Rate"),
    MTTR("Mean Time to Recovery");

    private final String displayName;

    MetricType(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }

    /**
     * Convert string value to enum
     * @param value string value
     * @return corresponding enum value
     */
    public static MetricType fromString(String value) {
        if (value == null) {
            return null;
        }
        
        for (MetricType type : MetricType.values()) {
            if (type.name().equalsIgnoreCase(value) || 
                type.displayName.equalsIgnoreCase(value)) {
                return type;
            }
        }
        
        throw new IllegalArgumentException("Unknown metric type: " + value);
    }
}
