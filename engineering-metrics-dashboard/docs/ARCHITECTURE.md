# Engineering Metrics Dashboard - Architecture Documentation

## Overview

The Engineering Metrics Dashboard is a Java-based web application designed to calculate and display key engineering metrics: Change Failure Rate (CFR) and Mean Time to Recovery (MTTR). The system integrates with PagerDuty for incident data and Jenkins for deployment data.

## Architecture Decisions

### Technology Stack

#### Backend Framework: Spring Boot 3.2
**Rationale**: 
- Mature, production-ready framework with excellent ecosystem
- Built-in support for REST APIs, data access, and monitoring
- Strong community support and extensive documentation
- Easy integration with external APIs and databases

#### Database: PostgreSQL
**Rationale**:
- Excellent performance for time-series data queries
- JSONB support for flexible metadata storage
- Strong ACID compliance for data integrity
- Advanced indexing capabilities for date-range queries
- Proven scalability for analytics workloads

#### Data Access: Spring Data JPA with Hibernate
**Rationale**:
- Type-safe query methods reduce SQL errors
- Automatic query optimization
- Built-in caching and lazy loading
- Easy repository pattern implementation

#### Migration Tool: Flyway
**Rationale**:
- Version-controlled database schema changes
- Automatic migration on application startup
- Rollback capabilities for production deployments
- Team collaboration on schema changes

### System Architecture

```
┌─────────────────┐    ┌─────────────────┐    ┌─────────────────┐
│   Frontend      │    │   Backend       │    │   Database      │
│   (HTML/JS)     │◄──►│   (Spring Boot) │◄──►│   (PostgreSQL)  │
└─────────────────┘    └─────────────────┘    └─────────────────┘
                              │
                              ▼
                    ┌─────────────────┐
                    │  External APIs  │
                    │  - PagerDuty    │
                    │  - Jenkins      │
                    └─────────────────┘
```

### Core Components

#### 1. Data Layer
- **Entities**: JPA entities representing deployments, incidents, and metrics cache
- **Repositories**: Spring Data repositories with custom queries for metrics calculation
- **Database Schema**: Optimized for time-series queries with proper indexing

#### 2. Service Layer
- **MetricsService**: Core business logic for CFR and MTTR calculations
- **Integration Services**: Future services for PagerDuty and Jenkins API integration
- **Cache Management**: Intelligent caching to improve performance

#### 3. Controller Layer
- **MetricsController**: REST API endpoints for metrics retrieval
- **Error Handling**: Comprehensive error responses and logging
- **Input Validation**: Request parameter validation and sanitization

#### 4. Frontend
- **Single Page Application**: Simple HTML/JavaScript interface
- **Responsive Design**: Mobile-friendly dashboard
- **Real-time Updates**: Auto-refresh and manual refresh capabilities

## Database Design

### Schema Overview

```sql
deployments
├── id (BIGSERIAL PRIMARY KEY)
├── deployment_id (VARCHAR UNIQUE)
├── job_name (VARCHAR)
├── build_number (INTEGER)
├── status (VARCHAR) -- SUCCESS, FAILURE, UNSTABLE, ABORTED
├── started_at (TIMESTAMP)
├── completed_at (TIMESTAMP)
├── duration_seconds (INTEGER)
├── jenkins_url (VARCHAR)
├── branch_name (VARCHAR)
├── commit_hash (VARCHAR)
├── created_at (TIMESTAMP)
└── updated_at (TIMESTAMP)

incidents
├── id (BIGSERIAL PRIMARY KEY)
├── incident_id (VARCHAR UNIQUE)
├── incident_number (INTEGER)
├── title (VARCHAR)
├── description (TEXT)
├── status (VARCHAR) -- triggered, acknowledged, resolved
├── urgency (VARCHAR) -- high, low
├── priority (VARCHAR) -- P1, P2, P3, P4, P5
├── created_at (TIMESTAMP)
├── acknowledged_at (TIMESTAMP)
├── resolved_at (TIMESTAMP)
├── service_id (VARCHAR)
├── service_name (VARCHAR)
├── escalation_policy_id (VARCHAR)
├── escalation_policy_name (VARCHAR)
├── assigned_to_user_id (VARCHAR)
├── assigned_to_user_name (VARCHAR)
├── pagerduty_url (VARCHAR)
├── last_status_change_at (TIMESTAMP)
└── updated_at (TIMESTAMP)

metrics_cache
├── id (BIGSERIAL PRIMARY KEY)
├── metric_type (VARCHAR) -- CFR, MTTR
├── time_range (VARCHAR) -- 7d, 30d, 90d, custom
├── start_date (DATE)
├── end_date (DATE)
├── value (DECIMAL)
├── metadata (JSONB)
├── calculated_at (TIMESTAMP)
└── expires_at (TIMESTAMP)
```

### Indexing Strategy

**Performance-Critical Indexes**:
- `idx_deployments_started_at` - For date range queries
- `idx_incidents_created_at` - For incident date filtering
- `idx_incidents_resolved_at` - For MTTR calculations
- `idx_metrics_cache_type_range` - For cache lookups

**Composite Indexes**:
- `(metric_type, time_range, start_date, end_date)` - Unique cache entries
- `(status, started_at)` - Deployment status filtering

## Metrics Calculation Logic

### Change Failure Rate (CFR)
```
CFR = Number of Incidents / Number of Deployments
```

**Implementation Details**:
- Counts all incidents created within the specified date range
- Counts all deployments started within the specified date range
- Returns 0 if no deployments exist (avoid division by zero)
- Result cached for performance optimization

**Assumptions**:
- All incidents are considered failures (can be refined to specific incident types)
- Deployment count includes all statuses (successful and failed)
- Time range is based on deployment start time and incident creation time

### Mean Time to Recovery (MTTR)
```
MTTR = Sum of (Resolved Time - Created Time) / Number of Resolved Incidents
```

**Implementation Details**:
- Only considers incidents that have been resolved
- Calculates time difference in seconds, converts to hours
- Filters incidents resolved within the specified date range
- Returns 0 if no resolved incidents exist

**Assumptions**:
- Recovery time is measured from incident creation to resolution
- Only resolved incidents contribute to MTTR calculation
- Time is measured in hours for better readability

## Caching Strategy

### Cache Design
- **Cache Key**: Combination of metric type, time range, start date, and end date
- **TTL**: Configurable (default 30 minutes)
- **Storage**: Database table for persistence across restarts
- **Cleanup**: Automatic cleanup of expired entries

### Cache Benefits
- **Performance**: Avoid expensive calculations for repeated requests
- **Scalability**: Reduce database load for common time ranges
- **Consistency**: Ensure same results for identical requests within TTL

### Cache Invalidation
- **Time-based**: Automatic expiration after TTL
- **Manual**: API endpoint to clear expired entries
- **Selective**: Future capability to invalidate specific metrics

## Scalability Considerations

### Database Scalability
1. **Partitioning**: Table partitioning by date for large datasets
2. **Read Replicas**: Separate read replicas for metrics queries
3. **Connection Pooling**: Optimized connection pool configuration
4. **Query Optimization**: Efficient queries with proper indexing

### Application Scalability
1. **Horizontal Scaling**: Stateless application design allows multiple instances
2. **Load Balancing**: Standard load balancer configuration
3. **Caching**: Multi-level caching (application + database)
4. **Async Processing**: Future background processing for data synchronization

### Data Volume Handling
- **Batch Processing**: Efficient bulk data operations
- **Data Archiving**: Archive old data to maintain performance
- **Incremental Updates**: Only process new/changed data
- **Monitoring**: Track data volume and performance metrics

## Security Considerations

### API Security
- **Input Validation**: Comprehensive request parameter validation
- **SQL Injection Prevention**: Parameterized queries via JPA
- **Rate Limiting**: Future implementation of API rate limiting
- **Authentication**: Future OAuth2/JWT implementation

### Data Security
- **Encryption**: Database encryption at rest
- **Access Control**: Database user with minimal required permissions
- **Audit Logging**: Track data access and modifications
- **Backup Security**: Encrypted database backups

### External API Security
- **Token Management**: Secure storage of API tokens
- **HTTPS Only**: All external API calls over HTTPS
- **Token Rotation**: Support for API token rotation
- **Error Handling**: Avoid exposing sensitive information in errors

## Monitoring and Observability

### Application Monitoring
- **Health Checks**: Built-in Spring Boot Actuator endpoints
- **Metrics**: JVM metrics, database connection pool, custom business metrics
- **Logging**: Structured logging with correlation IDs
- **Alerting**: Future integration with monitoring systems

### Performance Monitoring
- **Query Performance**: Database query execution time tracking
- **Cache Hit Rates**: Monitor cache effectiveness
- **API Response Times**: Track endpoint performance
- **Resource Usage**: CPU, memory, and database connection monitoring

### Business Metrics Monitoring
- **Data Freshness**: Track when data was last updated
- **Calculation Accuracy**: Validate metrics calculations
- **Data Quality**: Monitor for missing or invalid data
- **Usage Patterns**: Track which metrics are accessed most frequently

## Future Enhancements

### Short-term (Next 3 months)
1. **Data Synchronization**: Automated data fetching from PagerDuty and Jenkins
2. **Advanced Filtering**: Filter by service, team, or deployment type
3. **Trend Analysis**: Historical trend visualization
4. **Alerting**: Threshold-based alerting for metrics

### Medium-term (3-6 months)
1. **Additional Metrics**: Lead time, deployment frequency
2. **Dashboard Customization**: User-configurable dashboards
3. **Data Export**: CSV/JSON export capabilities
4. **API Documentation**: OpenAPI/Swagger documentation

### Long-term (6+ months)
1. **Machine Learning**: Predictive analytics and anomaly detection
2. **Multi-tenant**: Support for multiple teams/organizations
3. **Advanced Visualization**: Interactive charts and graphs
4. **Integration Hub**: Support for additional tools (GitHub, Jira, etc.)

## Trade-offs and Assumptions

### Performance vs. Accuracy
- **Trade-off**: Caching improves performance but may show slightly stale data
- **Decision**: Acceptable for business metrics that don't require real-time accuracy
- **Mitigation**: Configurable cache TTL based on business requirements

### Simplicity vs. Flexibility
- **Trade-off**: Simple metric definitions vs. complex business rules
- **Decision**: Start with standard definitions, add flexibility later
- **Mitigation**: Extensible architecture allows for future customization

### Data Consistency vs. Availability
- **Trade-off**: Strong consistency vs. high availability during external API failures
- **Decision**: Prioritize availability with eventual consistency
- **Mitigation**: Robust error handling and retry mechanisms

### Storage vs. Performance
- **Trade-off**: Detailed audit logs vs. database storage requirements
- **Decision**: Balance between useful logging and storage costs
- **Mitigation**: Configurable log retention and archiving policies
