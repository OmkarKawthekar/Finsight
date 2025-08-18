#!/bin/bash

# Personal Finance Tracker Deployment Script
# This script automates the deployment process

set -e  # Exit on any error

echo "🚀 Starting Personal Finance Tracker Deployment..."

# Colors for output
RED='\033[0;31m'
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
NC='\033[0m' # No Color

# Function to print colored output
print_status() {
    echo -e "${GREEN}[INFO]${NC} $1"
}

print_warning() {
    echo -e "${YELLOW}[WARNING]${NC} $1"
}

print_error() {
    echo -e "${RED}[ERROR]${NC} $1"
}

# Check if Docker is installed
check_docker() {
    if ! command -v docker &> /dev/null; then
        print_error "Docker is not installed. Please install Docker first."
        exit 1
    fi
    
    if ! command -v docker-compose &> /dev/null; then
        print_error "Docker Compose is not installed. Please install Docker Compose first."
        exit 1
    fi
    
    print_status "Docker and Docker Compose are installed."
}

# Build the application
build_app() {
    print_status "Building the application..."
    
    if [ -f "pom.xml" ]; then
        print_status "Building with Maven..."
        mvn clean package -DskipTests
        print_status "Application built successfully!"
    else
        print_error "pom.xml not found. Are you in the correct directory?"
        exit 1
    fi
}

# Deploy with Docker Compose
deploy_docker() {
    print_status "Deploying with Docker Compose..."
    
    # Stop existing containers
    print_status "Stopping existing containers..."
    docker-compose down 2>/dev/null || true
    
    # Build and start containers
    print_status "Building and starting containers..."
    docker-compose up -d --build
    
    # Wait for application to start
    print_status "Waiting for application to start..."
    sleep 30
    
    # Check if application is running
    if curl -f http://localhost:8080/actuator/health 2>/dev/null; then
        print_status "Application is running successfully!"
    else
        print_warning "Application might still be starting. Check logs with: docker-compose logs -f finance-app"
    fi
}

# Deploy traditional way
deploy_traditional() {
    print_status "Deploying traditionally..."
    
    # Check if Java is installed
    if ! command -v java &> /dev/null; then
        print_error "Java is not installed. Please install Java 17 or higher."
        exit 1
    fi
    
    # Check Java version
    JAVA_VERSION=$(java -version 2>&1 | head -n 1 | cut -d'"' -f2 | cut -d'.' -f1)
    if [ "$JAVA_VERSION" -lt 17 ]; then
        print_error "Java 17 or higher is required. Current version: $JAVA_VERSION"
        exit 1
    fi
    
    print_status "Java version check passed."
    
    # Run the application
    print_status "Starting the application..."
    nohup java -jar target/finance-0.0.1-SNAPSHOT.jar --spring.profiles.active=prod > app.log 2>&1 &
    
    # Wait for application to start
    print_status "Waiting for application to start..."
    sleep 30
    
    # Check if application is running
    if curl -f http://localhost:8080/actuator/health 2>/dev/null; then
        print_status "Application is running successfully!"
        print_status "Logs are available in app.log"
    else
        print_warning "Application might still be starting. Check logs with: tail -f app.log"
    fi
}

# Show deployment info
show_info() {
    echo ""
    echo "🎉 Deployment completed!"
    echo ""
    echo "📋 Application Information:"
    echo "   - Main Application: http://localhost:8080"
    echo "   - Real-Time Demo: http://localhost:8080/realtime-demo.html"
    echo "   - Health Check: http://localhost:8080/actuator/health"
    echo ""
    echo "📊 Useful Commands:"
    echo "   - View logs: docker-compose logs -f finance-app (Docker) or tail -f app.log (Traditional)"
    echo "   - Stop application: docker-compose down (Docker) or pkill -f finance (Traditional)"
    echo "   - Restart application: docker-compose restart finance-app (Docker)"
    echo ""
    echo "📚 Documentation:"
    echo "   - Deployment Guide: DEPLOYMENT.md"
    echo "   - Real-Time Features: REAL_TIME_FEATURES.md"
    echo ""
}

# Main deployment logic
main() {
    echo "Personal Finance Tracker - Deployment Script"
    echo "============================================="
    echo ""
    
    # Check prerequisites
    check_docker
    
    # Build application
    build_app
    
    # Choose deployment method
    echo ""
    echo "Choose deployment method:"
    echo "1. Docker Compose (Recommended)"
    echo "2. Traditional JAR deployment"
    echo ""
    read -p "Enter your choice (1 or 2): " choice
    
    case $choice in
        1)
            deploy_docker
            ;;
        2)
            deploy_traditional
            ;;
        *)
            print_error "Invalid choice. Please run the script again."
            exit 1
            ;;
    esac
    
    # Show deployment information
    show_info
}

# Run main function
main "$@"
