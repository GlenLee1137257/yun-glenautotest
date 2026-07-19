#!/bin/bash
# Glen AutoTest Platform - Launch Script
# Run on cloud server

APP_DIR=/opt/yun-glenautotest

# Environment
export CHROME_BINARY_PATH=/usr/bin/google-chrome
export CHROME_DRIVER_PATH=/usr/local/bin/chromedriver
export JAVA_OPTS="-Xmx512m"

echo "=== Starting Glen AutoTest Platform ==="

# Kill old processes
pkill -f "glen-account" 2>/dev/null
pkill -f "glen-data" 2>/dev/null
pkill -f "glen-engine" 2>/dev/null
pkill -f "glen-gateway" 2>/dev/null
sleep 2

# Start account-service
echo "Starting account-service..."
nohup java $JAVA_OPTS -jar $APP_DIR/backend/glen-account/target/glen-account.jar > /tmp/account.log 2>&1 &
sleep 15

# Start data-service
echo "Starting data-service..."
nohup java $JAVA_OPTS -jar $APP_DIR/backend/glen-data/target/glen-data.jar > /tmp/data.log 2>&1 &
sleep 10

# Start engine-service
echo "Starting engine-service..."
nohup java $JAVA_OPTS -jar $APP_DIR/backend/glen-engine/target/glen-engine.jar > /tmp/engine.log 2>&1 &
sleep 15

# Start gateway
echo "Starting gateway..."
nohup java $JAVA_OPTS -jar $APP_DIR/backend/glen-gateway/target/glen-gateway.jar > /tmp/gateway.log 2>&1 &
sleep 10

# Start frontend proxy
echo "Starting frontend proxy..."
nohup node $APP_DIR/frontend/proxy-server.cjs > /tmp/frontend.log 2>&1 &

sleep 5

echo "=== All services started ==="
echo "Frontend: http://$(curl -s ifconfig.me):5174"
echo ""
echo "Check logs: tail -f /tmp/*.log"
