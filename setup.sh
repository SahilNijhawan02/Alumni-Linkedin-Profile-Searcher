#!/bin/bash

echo "========================================"
echo "Alumni LinkedIn Profile Searcher Setup"
echo "========================================"
echo

echo "Starting PostgreSQL database..."
docker-compose up -d postgres
echo

echo "Waiting for database to be ready..."
sleep 10
echo

echo "Building the application..."
mvn clean install
echo

echo "Starting the application..."
mvn spring-boot:run
echo 