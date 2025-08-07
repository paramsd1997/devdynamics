# Engineering Metrics Dashboard

A comprehensive Java-based dashboard for tracking key engineering metrics: **Change Failure Rate (CFR)** and **Mean Time to Recovery (MTTR)**. Built with Spring Boot, PostgreSQL, and designed for scalability and maintainability.

## 🎯 Project Overview

This application provides REST APIs and a web dashboard to calculate and display engineering metrics by integrating with PagerDuty (incidents) and Jenkins (deployments). It's designed as a solution for the Technical Lead Coding Assignment.

### Key Features

- **Real-time Metrics Calculation**: CFR and MTTR with configurable time ranges
- **Performance Optimized**: Intelligent caching system for fast response times
- **Scalable Architecture**: Designed to handle growing data volumes efficiently
- **RESTful APIs**: Clean, well-documented endpoints for integration
- **Web Dashboard**: Responsive interface for metrics visualization
- **Production Ready**: Comprehensive logging, monitoring, and error handling

## 📊 Metrics Definitions

- **Change Failure Rate (CFR)** = Number of incidents / Number of deployments
- **Mean Time to Recovery (MTTR)** = Total recovery time of incidents / Number of incidents

## 🏗️ Architecture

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

### Technology Stack

- **Backend**: Java 17, Spring Boot 3.2, Spring Data JPA
- **Database**: PostgreSQL with Flyway migrations
- **Frontend**: HTML5, JavaScript (ES6+), CSS3
- **Testing**: JUnit 5, Mockito, Testcontainers
- **Build**: Maven 3.6+

## 🚀 Quick Start

### Prerequisites

- Java 17+
- Maven 3.6+
- PostgreSQL 12+
- Git

### Installation

1. **Clone the repository**
   ```bash
   git clone <repository-url>
   cd engineering-metrics-dashboard
   ```

2. **Set up PostgreSQL database**
   ```bash
   sudo -u postgres psql
   CREATE DATABASE engineering_metrics;
   CREATE USER metrics_user WITH PASSWORD 'metrics_password';
   GRANT ALL PRIVILEGES ON DATABASE engineering_metrics TO metrics_user;
   ```

3. **Configure environment variables**
   ```bash
   export DB_USERNAME=metrics_user
   export DB_PASSWORD=metrics_password
   export PAGERDUTY_API_TOKEN=your-pagerduty-token
   export JENKINS_BASE_URL=http://your-jenkins-url
   export JENKINS_USERNAME=your-jenkins-username
   export JENKINS_API_TOKEN=your-jenkins-token
   ```

4. **Build and run**
   ```bash
   ./mvnw clean compile
   ./mvnw flyway:migrate
   ./mvnw spring-boot:run
   ```

5. **Access the application**
   - API: `http://localhost:8080/api`
   - Dashboard: `http://localhost:8080`

## 📚 API Documentation

### Core Endpoints

#### Get Change Failure Rate
```bash
GET /api/metrics/cfr?range=30d
GET /api/metrics/cfr?range=custom&startDate=2024-01-01T00:00:00&endDate=2024-01-31T23:59:59
```

#### Get Mean Time to Recovery
```bash
GET /api/metrics/mttr?range=30d
```

#### Get Dashboard Metrics (Combined)
```bash
GET /api/metrics/dashboard?range=30d
```

#### Utility Endpoints
```bash
GET /api/metrics/health              # Health check
GET /api/metrics/cache/stats         # Cache statistics
DELETE /api/metrics/cache/expired    # Clear expired cache
```

### Response Examples

#### Dashboard Response
```json
{
  "metrics": {
    "changeFailureRate": {
      "value": 0.15,
      "percentage": 15.00,
      "description": "Incidents per deployment"
    },
    "meanTimeToRecovery": {
      "value": 2.5,
      "unit": "hours",
      "description": "Average incident resolution time"
    }
  },
  "deployments": {
    "total": 20,
    "successful": 17,
    "failed": 3,
    "successRate": 85.00
  },
  "incidents": {
    "total": 3,
    "resolved": 2,
    "active": 1
  },
  "timeRange": "30d",
  "startDate": "2024-01-01T00:00:00",
  "endDate": "2024-01-31T23:59:59"
}
```

## 🗄️ Database Schema

### Core Tables

- **deployments**: Jenkins deployment data with status and timing
- **incidents**: PagerDuty incident data with resolution tracking
- **metrics_cache**: Performance optimization cache for calculated metrics

### Key Indexes

- Date-based indexes for efficient time-range queries
- Composite indexes for cache lookups
- Status-based indexes for filtering

## 🧪 Testing

### Run Tests
```bash
# Unit tests
./mvnw test

# Integration tests
./mvnw test -Dtest=*IntegrationTest

# All tests with coverage
./mvnw clean test jacoco:report
```

### Test Data
```sql
-- Sample deployments
INSERT INTO deployments (deployment_id, job_name, build_number, status, started_at) VALUES
('deploy-001', 'web-app', 123, 'SUCCESS', '2024-01-15 10:00:00'),
('deploy-002', 'api-service', 124, 'FAILURE', '2024-01-16 14:30:00');

-- Sample incidents
INSERT INTO incidents (incident_id, title, status, created_at, resolved_at) VALUES
('INC-001', 'Database Timeout', 'RESOLVED', '2024-01-16 15:00:00', '2024-01-16 16:30:00');
```

## 📈 Performance & Scalability

### Caching Strategy
- **Database-backed cache** for persistence across restarts
- **Configurable TTL** (default 30 minutes)
- **Automatic cleanup** of expired entries

### Database Optimization
- **Efficient indexing** for date-range queries
- **Connection pooling** for concurrent requests
- **Query optimization** with JPA/Hibernate

### Scalability Features
- **Stateless design** for horizontal scaling
- **Partitioning support** for large datasets
- **Read replica compatibility** for analytics workloads

## 🔧 Configuration

### Application Properties
```yaml
# Database
spring.datasource.url=jdbc:postgresql://localhost:5432/engineering_metrics
spring.datasource.username=${DB_USERNAME}
spring.datasource.password=${DB_PASSWORD}

# External APIs
pagerduty.api.token=${PAGERDUTY_API_TOKEN}
jenkins.api.base-url=${JENKINS_BASE_URL}
jenkins.api.username=${JENKINS_USERNAME}
jenkins.api.token=${JENKINS_API_TOKEN}

# Caching
metrics.cache.ttl-minutes=30
```

## 📋 Project Structure

```
src/
├── main/java/com/engineering/metrics/
│   ├── model/              # JPA entities
│   ├── repository/         # Data access layer
│   ├── service/           # Business logic
│   ├── controller/        # REST controllers
│   └── config/           # Configuration classes
├── main/resources/
│   ├── db/migration/     # Flyway SQL migrations
│   ├── static/          # Frontend assets
│   └── application.yml  # Configuration
└── test/java/           # Unit and integration tests

docs/
├── SETUP.md            # Detailed setup instructions
├── ARCHITECTURE.md     # Architecture decisions
└── API.md             # API documentation
```

## 🔒 Security Considerations

- **Input validation** on all API endpoints
- **SQL injection prevention** via parameterized queries
- **Secure credential management** via environment variables
- **HTTPS enforcement** for external API calls

## 📊 Monitoring & Observability

- **Health check endpoints** via Spring Boot Actuator
- **Structured logging** with correlation IDs
- **Custom metrics** for business KPIs
- **Cache performance monitoring**

## 🚀 Production Deployment

### Docker Deployment
```dockerfile
FROM openjdk:17-jre-slim
COPY target/engineering-metrics-dashboard-1.0.0.jar app.jar
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "/app.jar"]
```

### Environment Setup
```bash
# Production environment variables
export SPRING_PROFILES_ACTIVE=prod
export DB_USERNAME=prod_user
export DB_PASSWORD=secure_password
export PAGERDUTY_API_TOKEN=prod_token
export JENKINS_BASE_URL=https://jenkins.company.com
```

## 🔮 Future Enhancements

### Short-term
- [ ] Automated data synchronization from PagerDuty/Jenkins
- [ ] Advanced filtering (by service, team, deployment type)
- [ ] Trend analysis and historical visualization
- [ ] Threshold-based alerting

### Long-term
- [ ] Additional DORA metrics (Lead Time, Deployment Frequency)
- [ ] Machine learning for predictive analytics
- [ ] Multi-tenant support
- [ ] Advanced dashboard customization

## 🤝 Contributing

1. Fork the repository
2. Create a feature branch (`git checkout -b feature/amazing-feature`)
3. Commit your changes (`git commit -m 'Add amazing feature'`)
4. Push to the branch (`git push origin feature/amazing-feature`)
5. Open a Pull Request

## 📄 License

This project is licensed under the MIT License - see the [LICENSE](LICENSE) file for details.

## 📞 Support

For questions, issues, or feature requests:
- Create an issue in the GitHub repository
- Review the [SETUP.md](docs/SETUP.md) for detailed configuration
- Check [ARCHITECTURE.md](docs/ARCHITECTURE.md) for design decisions

---

**Built with ❤️ for engineering excellence**
