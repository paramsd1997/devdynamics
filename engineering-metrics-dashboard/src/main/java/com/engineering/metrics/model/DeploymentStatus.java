package com.engineering.metrics.model;

/**
 * Enum representing the status of a deployment
 */
public enum DeploymentStatus {
    SUCCESS("SUCCESS"),
    FAILURE("FAILURE"),
    UNSTABLE("UNSTABLE"),
    ABORTED("ABORTED"),
    IN_PROGRESS("IN_PROGRESS");

    private final String value;

    DeploymentStatus(String value) {
        this.value = value;
    }

    public String getValue() {
        return value;
    }

    /**
     * Check if the deployment status indicates a failure
     * @return true if the deployment failed
     */
    public boolean isFailure() {
        return this == FAILURE || this == UNSTABLE || this == ABORTED;
    }

    /**
     * Check if the deployment status indicates success
     * @return true if the deployment was successful
     */
    public boolean isSuccess() {
        return this == SUCCESS;
    }

    /**
     * Check if the deployment is still in progress
     * @return true if the deployment is still running
     */
    public boolean isInProgress() {
        return this == IN_PROGRESS;
    }

    /**
     * Convert string value to enum
     * @param value string value
     * @return corresponding enum value
     */
    public static DeploymentStatus fromString(String value) {
        if (value == null) {
            return null;
        }
        
        for (DeploymentStatus status : DeploymentStatus.values()) {
            if (status.value.equalsIgnoreCase(value)) {
                return status;
            }
        }
        
        // Handle common Jenkins status variations
        switch (value.toUpperCase()) {
            case "FAILED":
                return FAILURE;
            case "SUCCESSFUL":
                return SUCCESS;
            case "CANCELLED":
                return ABORTED;
            default:
                throw new IllegalArgumentException("Unknown deployment status: " + value);
        }
    }
}
