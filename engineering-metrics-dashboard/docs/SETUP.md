# Engineering Metrics Dashboard - Setup Guide

This guide provides detailed instructions for setting up and running the Engineering Metrics Dashboard locally.

## Prerequisites

- **Java 17** or higher
- **Maven 3.6+**
- **PostgreSQL 12+**
- **Git**
- **PagerDuty Account** (for testing)
- **Jenkins Instance** (for testing)

## Quick Start

### 1. Clone the Repository

```bash
git clone <repository-url>
cd engineering-metrics-dashboard
```

### 2. Database Setup

#### Install PostgreSQL
```bash
# Ubuntu/Debian
sudo apt update
sudo apt install postgresql postgresql-contrib

# macOS
brew install postgresql
brew services start postgresql

# Windows
# Download and install from https://www.postgresql.org/download/windows/
```

#### Create Database and User
```bash
sudo -u postgres psql

-- Create database
CREATE DATABASE engineering_metrics;

-- Create user
CREATE USER metrics_user WITH PASSWORD 'metrics_password';

-- Grant privileges
GRANT ALL PRIVILEGES ON DATABASE engineering_metrics TO metrics_user;

-- Exit
\q
```

### 3. Environment Configuration

Create environment variables or update `application.yml`:

```bash
export DB_USERNAME=metrics_user
export DB_PASSWORD=metrics_password
export PAGERDUTY_API_TOKEN=your-pagerduty-token
export JENKINS_BASE_URL=http://your-jenkins-url
export JENKINS_USERNAME=your-jenkins-username
export JENKINS_API_TOKEN=your-jenkins-token
```

### 4. Build and Run

```bash
# Build the application
./mvnw clean compile

# Run database migrations
./mvnw flyway:migrate

# Start the application
./mvnw spring-boot:run
```

The application will be available at: `http://localhost:8080/api`

## Detailed Configuration

### Database Configuration

The application uses PostgreSQL by default. Configuration is in `src/main/resources/application.yml`:

```yaml
spring:
  datasource:
    url: jdbc:postgresql://localhost:5432/engineering_metrics
    username: ${DB_USERNAME:metrics_user}
    password: ${DB_PASSWORD:metrics_password}
```

For different database setups:

#### Docker PostgreSQL
```bash
docker run --name postgres-metrics \
  -e POSTGRES_DB=engineering_metrics \
  -e POSTGRES_USER=metrics_user \
  -e POSTGRES_PASSWORD=metrics_password \
  -p 5432:5432 \
  -d postgres:13
```

#### Cloud Database (AWS RDS)
```yaml
spring:
  datasource:
    url: jdbc:postgresql://your-rds-endpoint:5432/engineering_metrics
    username: your-username
    password: your-password
```

### External API Configuration

#### PagerDuty Setup

1. **Create PagerDuty Account**
   - Sign up at https://www.pagerduty.com/
   - Create a test service for generating incidents

2. **Generate API Token**
   - Go to Configuration → API Access
   - Create a new API token with read permissions
   - Copy the token

3. **Configure Application**
   ```yaml
   pagerduty:
     api:
       base-url: https://api.pagerduty.com
       token: your-pagerduty-token
   ```

#### Jenkins Setup

1. **Jenkins Instance**
   - Use existing Jenkins or set up locally:
   ```bash
   docker run -p 8080:8080 -p 50000:50000 jenkins/jenkins:lts
   ```

2. **Create API Token**
   - Go to User → Configure → API Token
   - Generate new token

3. **Configure Application**
   ```yaml
   jenkins:
     api:
       base-url: http://localhost:8080
       username: admin
       token: your-jenkins-token
   ```

## API Endpoints

### Core Metrics

#### Change Failure Rate
```bash
# Last 30 days (default)
curl "http://localhost:8080/api/metrics/cfr"

# Last 7 days
curl "http://localhost:8080/api/metrics/cfr?range=7d"

# Custom date range
curl "http://localhost:8080/api/metrics/cfr?range=custom&startDate=2024-01-01T00:00:00&endDate=2024-01-31T23:59:59"
```

#### Mean Time to Recovery
```bash
# Last 30 days (default)
curl "http://localhost:8080/api/metrics/mttr"

# Last 90 days
curl "http://localhost:8080/api/metrics/mttr?range=90d"
```

#### Dashboard (Combined Metrics)
```bash
curl "http://localhost:8080/api/metrics/dashboard?range=30d"
```

### Utility Endpoints

#### Health Check
```bash
curl "http://localhost:8080/api/metrics/health"
```

#### Cache Statistics
```bash
curl "http://localhost:8080/api/metrics/cache/stats"
```

#### Clear Expired Cache
```bash
curl -X DELETE "http://localhost:8080/api/metrics/cache/expired"
```

## Testing

### Run Unit Tests
```bash
./mvnw test
```

### Run Integration Tests
```bash
./mvnw test -Dtest=*IntegrationTest
```

### Manual Testing with Sample Data

#### Insert Sample Deployments
```sql
INSERT INTO deployments (deployment_id, job_name, build_number, status, started_at, completed_at, duration_seconds, jenkins_url) VALUES
('deploy-001', 'web-app-deploy', 123, 'SUCCESS', '2024-01-15 10:00:00', '2024-01-15 10:05:00', 300, 'http://jenkins/job/web-app-deploy/123'),
('deploy-002', 'api-deploy', 124, 'FAILURE', '2024-01-16 14:30:00', '2024-01-16 14:35:00', 300, 'http://jenkins/job/api-deploy/124'),
('deploy-003', 'web-app-deploy', 125, 'SUCCESS', '2024-01-17 09:15:00', '2024-01-17 09:20:00', 300, 'http://jenkins/job/web-app-deploy/125');
```

#### Insert Sample Incidents
```sql
INSERT INTO incidents (incident_id, incident_number, title, status, urgency, priority, created_at, acknowledged_at, resolved_at, service_name, pagerduty_url) VALUES
('INC-001', 1001, 'Database Connection Timeout', 'RESOLVED', 'high', 'P1', '2024-01-16 15:00:00', '2024-01-16 15:05:00', '2024-01-16 16:30:00', 'Database Service', 'https://pagerduty.com/incidents/INC-001'),
('INC-002', 1002, 'API Rate Limit Exceeded', 'RESOLVED', 'low', 'P3', '2024-01-18 11:20:00', '2024-01-18 11:25:00', '2024-01-18 12:00:00', 'API Service', 'https://pagerduty.com/incidents/INC-002');
```

## Troubleshooting

### Common Issues

#### Database Connection Failed
```
Error: Connection to localhost:5432 refused
```
**Solution**: Ensure PostgreSQL is running and credentials are correct.

#### Flyway Migration Failed
```
Error: Migration failed
```
**Solution**: Check database permissions and existing schema.

#### API Token Invalid
```
Error: 401 Unauthorized from PagerDuty/Jenkins
```
**Solution**: Verify API tokens and permissions.

### Logging

Enable debug logging in `application.yml`:
```yaml
logging:
  level:
    com.engineering.metrics: DEBUG
    org.springframework.web: DEBUG
```

### Performance Tuning

#### Database Indexes
The application creates indexes automatically via migrations. For large datasets, consider:
- Partitioning tables by date
- Additional indexes on frequently queried columns

#### Cache Configuration
Adjust cache TTL in `application.yml`:
```yaml
metrics:
  cache:
    ttl-minutes: 60  # Increase for less frequent calculations
```

## Production Deployment

### Environment Variables
```bash
export SPRING_PROFILES_ACTIVE=prod
export DB_USERNAME=prod_user
export DB_PASSWORD=secure_password
export PAGERDUTY_API_TOKEN=prod_token
export JENKINS_BASE_URL=https://jenkins.company.com
export JENKINS_USERNAME=service_account
export JENKINS_API_TOKEN=prod_jenkins_token
```

### Docker Deployment
```dockerfile
FROM openjdk:17-jre-slim
COPY target/engineering-metrics-dashboard-1.0.0.jar app.jar
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "/app.jar"]
```

### Health Checks
Configure health check endpoints:
- Application: `http://localhost:8080/api/metrics/health`
- Actuator: `http://localhost:8080/actuator/health`

## Support

For issues and questions:
1. Check the logs for error details
2. Verify database connectivity
3. Confirm API credentials
4. Review the troubleshooting section

## Next Steps

After successful setup:
1. Configure data synchronization from PagerDuty and Jenkins
2. Set up monitoring and alerting
3. Customize metrics calculations as needed
4. Implement additional dashboards or reports
