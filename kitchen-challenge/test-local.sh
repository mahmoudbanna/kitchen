#!/bin/bash

echo "Starting Kitchen Challenge Application..."
java -jar target/kitchen-challenge-1.0.0.jar &
APP_PID=$!

# Wait for app to start
sleep 5

echo "Testing local order placement..."

# Test placing an order
curl -X POST http://localhost:8080/api/orders \
  -H "Content-Type: application/json" \
  -d '{"id":"test1","name":"Pizza","temp":"hot","freshness":120}'

echo -e "\n\nTesting order pickup..."

# Test picking up an order
curl -X DELETE http://localhost:8080/api/orders/test1

echo -e "\n\nStopping application..."
kill $APP_PID

echo "Test completed!"
