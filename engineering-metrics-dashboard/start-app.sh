#!/bin/bash

# Engineering Metrics Dashboard Startup Script

echo "🚀 Starting Engineering Metrics Dashboard..."

# Set environment variables
export DB_USERNAME=metrics_user
export DB_PASSWORD=metrics_password
export PAGERDUTY_API_TOKEN=dummy-token
export JENKINS_BASE_URL=http://localhost:8080
export JENKINS_USERNAME=admin
export JENKINS_API_TOKEN=dummy-token

# Check if PostgreSQL is running
if ! pg_isready >/dev/null 2>&1; then
    echo "❌ PostgreSQL is not running. Please start PostgreSQL first."
    exit 1
fi

# Check if database exists
if ! sudo -u postgres psql -lqt | cut -d \| -f 1 | grep -qw engineering_metrics; then
    echo "📊 Creating database..."
    sudo -u postgres psql -c "CREATE DATABASE engineering_metrics;"
    sudo -u postgres psql -c "CREATE USER metrics_user WITH PASSWORD 'metrics_password';"
    sudo -u postgres psql -c "GRANT ALL PRIVILEGES ON DATABASE engineering_metrics TO metrics_user;"
fi

# Find available port
PORT=8081
while netstat -tlnp 2>/dev/null | grep -q ":$PORT " || ss -tlnp 2>/dev/null | grep -q ":$PORT "; do
    PORT=$((PORT + 1))
done

echo "🌐 Starting application on port $PORT..."

# Start the application
java -jar target/engineering-metrics-dashboard-1.0.0.jar --server.port=$PORT &
APP_PID=$!

echo "✅ Application started with PID: $APP_PID"
echo "🌐 Dashboard URL: http://localhost:$PORT/api/"
echo "📊 API Base URL: http://localhost:$PORT/api/metrics/"

# Wait for application to start
echo "⏳ Waiting for application to start..."
for i in {1..30}; do
    if curl -s http://localhost:$PORT/api/metrics/health >/dev/null 2>&1; then
        echo "✅ Application is ready!"
        echo ""
        echo "📋 Available endpoints:"
        echo "  • Health: http://localhost:$PORT/api/metrics/health"
        echo "  • CFR: http://localhost:$PORT/api/metrics/cfr?range=30d"
        echo "  • MTTR: http://localhost:$PORT/api/metrics/mttr?range=30d"
        echo "  • Dashboard: http://localhost:$PORT/api/metrics/dashboard?range=30d"
        echo "  • Web UI: http://localhost:$PORT/api/"
        echo ""
        echo "🛑 To stop the application, run: kill $APP_PID"
        exit 0
    fi
    sleep 2
done

echo "❌ Application failed to start within 60 seconds"
kill $APP_PID 2>/dev/null
exit 1
