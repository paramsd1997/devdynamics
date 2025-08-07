# Engineering Metrics Dashboard - Build & Run Guide

## 🏗️ Build Status

✅ **Successfully Built!**

The application has been compiled and packaged into a runnable JAR file:
- **JAR Location**: `target/engineering-metrics-dashboard-1.0.0.jar`
- **Size**: ~57MB (includes all dependencies)
- **Java Version**: 17+
- **Build Tool**: Maven

## 🚀 Quick Start

### Prerequisites
- Java 17 or higher
- PostgreSQL 12+ (running and accessible)
- Port 8081+ available (application will find next available port)

### 1. Start the Application
```bash
./start-app.sh
```

This script will:
- Set up the database if needed
- Find an available port
- Start the application
- Display all available endpoints

### 2. Run the Demo
```bash
./demo.sh
```

This will:
- Insert sample deployment and incident data
- Test all API endpoints
- Display calculated metrics

## 📊 Application Features

### Core Metrics
- **Change Failure Rate (CFR)**: Percentage of deployments that result in incidents
- **Mean Time to Recovery (MTTR)**: Average time to resolve incidents

### API Endpoints
- `GET /api/metrics/health` - Health check
- `GET /api/metrics/cfr?range=30d` - Change Failure Rate
- `GET /api/metrics/mttr?range=30d` - Mean Time to Recovery  
- `GET /api/metrics/dashboard?range=30d` - Combined dashboard data
- `GET /api/metrics/cache/stats` - Cache performance statistics
- `DELETE /api/metrics/cache/expired` - Clear expired cache entries

### Web Dashboard
- Responsive HTML/JavaScript interface
- Real-time metrics visualization
- Available at: `http://localhost:PORT/api/`

## 🔧 Manual Build & Run

### Build from Source
```bash
# Clean and compile
./mvnw clean compile

# Run tests
./mvnw test

# Package application
./mvnw clean package -DskipTests
```

### Manual Database Setup
```bash
# Create database and user
sudo -u postgres psql -c "CREATE DATABASE engineering_metrics;"
sudo -u postgres psql -c "CREATE USER metrics_user WITH PASSWORD 'metrics_password';"
sudo -u postgres psql -c "GRANT ALL PRIVILEGES ON DATABASE engineering_metrics TO metrics_user;"
```

### Manual Application Start
```bash
# Set environment variables
export DB_USERNAME=metrics_user
export DB_PASSWORD=metrics_password
export PAGERDUTY_API_TOKEN=your-token
export JENKINS_BASE_URL=http://your-jenkins
export JENKINS_USERNAME=your-username
export JENKINS_API_TOKEN=your-token

# Run application
java -jar target/engineering-metrics-dashboard-1.0.0.jar --server.port=8081
```

## 📈 Sample Data

The demo script inserts realistic sample data:

### Deployments (10 total)
- 8 successful deployments
- 2 failed deployments
- Across 3 services: web-app, api-service, database

### Incidents (4 total)
- 3 resolved incidents
- 1 active incident
- Various priorities and resolution times

### Expected Metrics
- **CFR**: 40% (4 incidents / 10 deployments)
- **MTTR**: ~1.5 hours average resolution time

## 🧪 Testing the Application

### Health Check
```bash
curl http://localhost:8081/api/metrics/health
```

### Get Metrics
```bash
# Change Failure Rate
curl "http://localhost:8081/api/metrics/cfr?range=30d"

# Mean Time to Recovery
curl "http://localhost:8081/api/metrics/mttr?range=30d"

# Dashboard (combined)
curl "http://localhost:8081/api/metrics/dashboard?range=30d"
```

### Time Range Options
- `range=7d` - Last 7 days
- `range=30d` - Last 30 days (default)
- `range=90d` - Last 90 days
- `range=custom&startDate=2024-01-01T00:00:00&endDate=2024-12-31T23:59:59` - Custom range

## 🏗️ Architecture Overview

```
┌─────────────────┐    ┌─────────────────┐    ┌─────────────────┐
│   Web UI        │    │   Spring Boot   │    │   PostgreSQL    │
│   (HTML/JS)     │◄──►│   Application   │◄──►│   Database      │
└─────────────────┘    └─────────────────┘    └─────────────────┘
                              │
                              ▼
                    ┌─────────────────┐
                    │  External APIs  │
                    │  - PagerDuty    │
                    │  - Jenkins      │
                    └─────────────────┘
```

### Key Components
- **Controllers**: REST API endpoints
- **Services**: Business logic and metrics calculation
- **Repositories**: Data access layer with JPA
- **Models**: Entity classes for deployments, incidents, cache
- **Database**: PostgreSQL with Flyway migrations

## 🔍 Troubleshooting

### Port Already in Use
The start script automatically finds the next available port. If you need a specific port:
```bash
java -jar target/engineering-metrics-dashboard-1.0.0.jar --server.port=YOUR_PORT
```

### Database Connection Issues
1. Ensure PostgreSQL is running: `pg_isready`
2. Check database exists: `sudo -u postgres psql -l | grep engineering_metrics`
3. Verify user permissions: `sudo -u postgres psql -c "\\du"`

### Application Won't Start
1. Check Java version: `java -version` (requires 17+)
2. Check logs: `tail -f app.log` (if using background start)
3. Verify JAR file: `ls -la target/engineering-metrics-dashboard-1.0.0.jar`

## 📝 Configuration

### Environment Variables
- `DB_USERNAME` - Database username (default: metrics_user)
- `DB_PASSWORD` - Database password (default: metrics_password)
- `PAGERDUTY_API_TOKEN` - PagerDuty API token
- `JENKINS_BASE_URL` - Jenkins base URL
- `JENKINS_USERNAME` - Jenkins username
- `JENKINS_API_TOKEN` - Jenkins API token

### Application Properties
Key configurations in `application.yml`:
- Database connection settings
- Cache TTL (default: 30 minutes)
- Server port and context path
- Logging levels

## 🎯 Next Steps

1. **Production Deployment**: Configure with real PagerDuty and Jenkins credentials
2. **Data Sync**: Set up automated data synchronization
3. **Monitoring**: Add application monitoring and alerting
4. **Security**: Implement authentication and authorization
5. **Scaling**: Configure for horizontal scaling with load balancers

## 📞 Support

For issues or questions:
1. Check the main [README.md](README.md) for detailed documentation
2. Review [ARCHITECTURE.md](docs/ARCHITECTURE.md) for design decisions
3. Check [SETUP.md](docs/SETUP.md) for detailed setup instructions

---

**🎉 Congratulations! Your Engineering Metrics Dashboard is ready to use!**
