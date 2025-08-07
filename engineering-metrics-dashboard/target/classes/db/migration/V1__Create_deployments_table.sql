-- Create deployments table to store Jenkins deployment data
CREATE TABLE deployments (
    id BIGSERIAL PRIMARY KEY,
    deployment_id VARCHAR(255) UNIQUE NOT NULL,
    job_name VARCHAR(255) NOT NULL,
    build_number INTEGER NOT NULL,
    status VARCHAR(50) NOT NULL, -- SUCCESS, FAILURE, UNSTABLE, ABORTED
    started_at TIMESTAMP NOT NULL,
    completed_at TIMESTAMP,
    duration_seconds INTEGER,
    jenkins_url VARCHAR(500),
    branch_name VARCHAR(255),
    commit_hash VARCHAR(255),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Create indexes for performance
CREATE INDEX idx_deployments_started_at ON deployments(started_at);
CREATE INDEX idx_deployments_status ON deployments(status);
CREATE INDEX idx_deployments_job_name ON deployments(job_name);
CREATE INDEX idx_deployments_created_at ON deployments(created_at);

-- Create trigger to update updated_at timestamp
CREATE OR REPLACE FUNCTION update_updated_at_column()
RETURNS TRIGGER AS $$
BEGIN
    NEW.updated_at = CURRENT_TIMESTAMP;
    RETURN NEW;
END;
$$ language 'plpgsql';

CREATE TRIGGER update_deployments_updated_at 
    BEFORE UPDATE ON deployments 
    FOR EACH ROW 
    EXECUTE FUNCTION update_updated_at_column();
