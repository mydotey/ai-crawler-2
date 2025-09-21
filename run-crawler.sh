#!/bin/bash

# AI Web Crawler Runner Script
# Usage: ./run-crawler.sh <config-file.json>

if [ $# -eq 0 ]; then
    echo "Usage: $0 <config-file.json>"
    echo "Example: $0 config.json"
    exit 1
fi

CONFIG_FILE=$1
JAR_FILE="target/ai-crawler-2-1.0.0.jar"

# Always clean and build the project to ensure fresh build
echo "Building the project with clean package..."

# Check if Maven Wrapper exists, otherwise use system Maven
if [ -f "mvnw" ]; then
    ./mvnw clean package -DskipTests
elif command -v mvn >/dev/null 2>&1; then
    mvn clean package -DskipTests
else
    echo "Error: Maven not found. Please install Maven or use the Maven wrapper."
    exit 1
fi

# Check if build was successful
if [ ! -f "$JAR_FILE" ]; then
    echo "Build failed. Please check the build output."
    exit 1
fi

# Check if config file exists
if [ ! -f "$CONFIG_FILE" ]; then
    echo "Config file not found: $CONFIG_FILE"
    echo "Please create a JSON configuration file first."
    exit 1
fi

# Run the crawler
java -jar "$JAR_FILE" "$CONFIG_FILE"

echo "Crawling completed."