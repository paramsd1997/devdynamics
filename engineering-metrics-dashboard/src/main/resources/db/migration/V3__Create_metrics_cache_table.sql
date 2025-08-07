-- Create metrics cache table for performance optimization
CREATE TABLE metrics_cache (
    id BIGSERIAL PRIMARY KEY,
    metric_type VARCHAR(50) NOT NULL, -- CFR (Change Failure Rate), MTTR (Mean Time to Recovery)
    time_range VARCHAR(50) NOT NULL, -- 7d, 30d, 90d, custom
    start_date DATE NOT NULL,
    end_date DATE NOT NULL,
    value DECIMAL(10,4) NOT NULL,
    metadata JSONB, -- Additional metadata like count of incidents, deployments, etc.
    calculated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    expires_at TIMESTAMP NOT NULL
);

-- Create indexes for performance
CREATE INDEX idx_metrics_cache_type_range ON metrics_cache(metric_type, time_range);
CREATE INDEX idx_metrics_cache_dates ON metrics_cache(start_date, end_date);
CREATE INDEX idx_metrics_cache_expires_at ON metrics_cache(expires_at);
CREATE INDEX idx_metrics_cache_calculated_at ON metrics_cache(calculated_at);

-- Create unique constraint to prevent duplicate cache entries
CREATE UNIQUE INDEX idx_metrics_cache_unique 
    ON metrics_cache(metric_type, time_range, start_date, end_date);

-- Create view for active (non-expired) cache entries
CREATE VIEW active_metrics_cache AS
SELECT * FROM metrics_cache 
WHERE expires_at > CURRENT_TIMESTAMP;
