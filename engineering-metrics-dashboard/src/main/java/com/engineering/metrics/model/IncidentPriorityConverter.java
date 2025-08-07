package com.engineering.metrics.model;

import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

/**
 * JPA converter for IncidentPriority enum
 * Converts between enum values and database string values
 */
@Converter(autoApply = true)
public class IncidentPriorityConverter implements AttributeConverter<IncidentPriority, String> {

    @Override
    public String convertToDatabaseColumn(IncidentPriority priority) {
        if (priority == null) {
            return null;
        }
        return priority.getValue();
    }

    @Override
    public IncidentPriority convertToEntityAttribute(String value) {
        if (value == null) {
            return null;
        }
        return IncidentPriority.fromString(value);
    }
}
