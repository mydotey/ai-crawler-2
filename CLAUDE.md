# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## Project Overview

This is a Java 21 + Spring Boot 3.5.6 web crawler command-line application. The crawler:
- Takes JSON configuration files as input
- Crawls web pages and saves them as PDF files with preserved styling
- Supports nested link crawling with configurable depth and URL filtering
- Maintains Chinese character support in generated PDFs
- Runs as a Spring Boot CLI application without web server

## Expected Project Structure

Based on requirements, the project should include:
- `src/main/java/` - Java source code
- `src/test/java/` - Test code
- Configuration handling for JSON input
- Web crawling logic with PDF generation
- URL filtering and equality checking logic
- Shell script generation for easy execution
- Test configuration files

## Build and Development Commands

Since this is a new Spring Boot project, these commands will likely be needed:

```bash
# Build the project
./mvnw clean package

# Run tests
./mvnw test

# Run a specific test class
./mvnw test -Dtest=ClassName

# Run the application
java -jar target/ai-crawler-2-*.jar config.json

# Spring Boot dev tools (if included)
./mvnw spring-boot:run
```

## Key Technical Requirements

1. **JSON Configuration**: Support for cookies, startUrls, excludeUrls, depth, maxCount, output
2. **PDF Generation**: Generate PDFs that preserve web page styling and images
3. **URL Handling**: Host+path+param equality checking (case-insensitive, order-independent)
4. **Chinese Support**: Use fonts that support Chinese characters
5. **Shell Script**: Generate executable script for easy usage
6. **Testing**: Include test configuration files