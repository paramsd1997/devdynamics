-- Create incidents table to store PagerDuty incident data
CREATE TABLE incidents (
    id BIGSERIAL PRIMARY KEY,
    incident_id VARCHAR(255) UNIQUE NOT NULL,
    incident_number INTEGER,
    title VARCHAR(500) NOT NULL,
    description TEXT,
    status VARCHAR(50) NOT NULL, -- triggered, acknowledged, resolved
    urgency VARCHAR(50), -- high, low
    priority VARCHAR(50), -- P1, P2, P3, P4, P5
    created_at TIMESTAMP NOT NULL,
    acknowledged_at TIMESTAMP,
    resolved_at TIMESTAMP,
    service_id VARCHAR(255),
    service_name VARCHAR(255),
    escalation_policy_id VARCHAR(255),
    escalation_policy_name VARCHAR(255),
    assigned_to_user_id VARCHAR(255),
    assigned_to_user_name VARCHAR(255),
    pagerduty_url VARCHAR(500),
    last_status_change_at TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Create indexes for performance
CREATE INDEX idx_incidents_created_at ON incidents(created_at);
CREATE INDEX idx_incidents_resolved_at ON incidents(resolved_at);
CREATE INDEX idx_incidents_status ON incidents(status);
CREATE INDEX idx_incidents_service_name ON incidents(service_name);
CREATE INDEX idx_incidents_priority ON incidents(priority);
CREATE INDEX idx_incidents_urgency ON incidents(urgency);

-- Create trigger to update updated_at timestamp
CREATE TRIGGER update_incidents_updated_at 
    BEFORE UPDATE ON incidents 
    FOR EACH ROW 
    EXECUTE FUNCTION update_updated_at_column();
