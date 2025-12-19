#!/bin/bash

echo "Building Docker image..."
docker build -t kitchen-challenge .

echo "Docker image built successfully!"
echo ""
echo "To run with command line:"
echo "docker run kitchen-challenge --auth <your-token>"
echo ""
echo "To run as web service:"
echo "docker run -p 8080:8080 kitchen-challenge"
