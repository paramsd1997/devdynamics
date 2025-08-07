package com.engineering.metrics.model;

import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

/**
 * JPA converter for IncidentUrgency enum
 * Converts between enum values and database string values
 */
@Converter(autoApply = true)
public class IncidentUrgencyConverter implements AttributeConverter<IncidentUrgency, String> {

    @Override
    public String convertToDatabaseColumn(IncidentUrgency urgency) {
        if (urgency == null) {
            return null;
        }
        return urgency.getValue();
    }

    @Override
    public IncidentUrgency convertToEntityAttribute(String value) {
        if (value == null) {
            return null;
        }
        return IncidentUrgency.fromString(value);
    }
}
