#!/bin/bash

# Engineering Metrics Dashboard Demo Script

echo "🎯 Engineering Metrics Dashboard Demo"
echo "======================================"

# Check if application is running
if ! curl -s http://localhost:8081/api/metrics/health >/dev/null 2>&1; then
    echo "❌ Application is not running on port 8081"
    echo "Please run ./start-app.sh first"
    exit 1
fi

echo "✅ Application is running"
echo ""

# Insert sample deployment data
echo "📦 Inserting sample deployment data..."
sudo -u postgres psql -d engineering_metrics -c "
INSERT INTO deployments (deployment_id, job_name, build_number, status, started_at, completed_at, duration_seconds) VALUES
('deploy-001', 'web-app', 123, 'SUCCESS', '2025-07-15 10:00:00', '2025-07-15 10:05:00', 300),
('deploy-002', 'web-app', 124, 'SUCCESS', '2025-07-16 14:30:00', '2025-07-16 14:35:00', 300),
('deploy-003', 'api-service', 125, 'FAILURE', '2025-07-17 09:15:00', '2025-07-17 09:20:00', 300),
('deploy-004', 'web-app', 126, 'SUCCESS', '2025-07-18 16:45:00', '2025-07-18 16:50:00', 300),
('deploy-005', 'api-service', 127, 'SUCCESS', '2025-07-19 11:20:00', '2025-07-19 11:25:00', 300),
('deploy-006', 'web-app', 128, 'SUCCESS', '2025-07-20 13:10:00', '2025-07-20 13:15:00', 300),
('deploy-007', 'database', 129, 'FAILURE', '2025-07-21 08:30:00', '2025-07-21 08:35:00', 300),
('deploy-008', 'web-app', 130, 'SUCCESS', '2025-07-22 15:00:00', '2025-07-22 15:05:00', 300),
('deploy-009', 'api-service', 131, 'SUCCESS', '2025-07-23 12:45:00', '2025-07-23 12:50:00', 300),
('deploy-010', 'web-app', 132, 'SUCCESS', '2025-07-24 17:20:00', '2025-07-24 17:25:00', 300)
ON CONFLICT (deployment_id) DO NOTHING;
"

# Insert sample incident data
echo "🚨 Inserting sample incident data..."
sudo -u postgres psql -d engineering_metrics -c "
INSERT INTO incidents (incident_id, title, status, created_at, resolved_at, urgency, priority) VALUES
('INC-001', 'Database Connection Timeout', 'RESOLVED', '2025-07-17 09:30:00', '2025-07-17 11:30:00', 'high', 'P1'),
('INC-002', 'API Response Slow', 'RESOLVED', '2025-07-21 08:45:00', '2025-07-21 10:15:00', 'low', 'P3'),
('INC-003', 'Login Service Down', 'RESOLVED', '2025-07-25 14:20:00', '2025-07-25 15:45:00', 'high', 'P2'),
('INC-004', 'Payment Gateway Error', 'TRIGGERED', '2025-08-01 16:30:00', NULL, 'high', 'P1')
ON CONFLICT (incident_id) DO NOTHING;
"

echo "✅ Sample data inserted successfully!"
echo ""

# Test API endpoints
echo "🧪 Testing API endpoints..."
echo ""

echo "1. Health Check:"
curl -s http://localhost:8081/api/metrics/health | jq '.'
echo ""

echo "2. Change Failure Rate (30 days):"
curl -s "http://localhost:8081/api/metrics/cfr?range=30d" | jq '.'
echo ""

echo "3. Mean Time to Recovery (30 days):"
curl -s "http://localhost:8081/api/metrics/mttr?range=30d" | jq '.'
echo ""

echo "4. Dashboard Metrics (30 days):"
curl -s "http://localhost:8081/api/metrics/dashboard?range=30d" | jq '.'
echo ""

echo "5. Cache Statistics:"
curl -s "http://localhost:8081/api/metrics/cache/stats" | jq '.'
echo ""

echo "🎉 Demo completed successfully!"
echo ""
echo "📊 You can now:"
echo "  • View the web dashboard: http://localhost:8081/api/"
echo "  • Test different time ranges: ?range=7d, ?range=90d"
echo "  • Use custom date ranges: ?range=custom&startDate=2024-12-01T00:00:00&endDate=2024-12-31T23:59:59"
echo ""
echo "📈 Sample metrics calculated from:"
echo "  • 10 deployments (8 successful, 2 failed)"
echo "  • 4 incidents (3 resolved, 1 active)"
echo "  • CFR = 4/10 = 40% (incidents/deployments)"
echo "  • MTTR = Average resolution time of resolved incidents"
