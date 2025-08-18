@echo off
setlocal enabledelayedexpansion

echo 🚀 Starting Personal Finance Tracker Deployment...
echo.

REM Check if Docker is installed
docker --version >nul 2>&1
if %errorlevel% neq 0 (
    echo [ERROR] Docker is not installed. Please install Docker Desktop first.
    pause
    exit /b 1
)

docker-compose --version >nul 2>&1
if %errorlevel% neq 0 (
    echo [ERROR] Docker Compose is not installed. Please install Docker Compose first.
    pause
    exit /b 1
)

echo [INFO] Docker and Docker Compose are installed.

REM Build the application
echo [INFO] Building the application...
if exist "pom.xml" (
    echo [INFO] Building with Maven...
    call mvn clean package -DskipTests
    if %errorlevel% neq 0 (
        echo [ERROR] Build failed. Please check the errors above.
        pause
        exit /b 1
    )
    echo [INFO] Application built successfully!
) else (
    echo [ERROR] pom.xml not found. Are you in the correct directory?
    pause
    exit /b 1
)

echo.
echo Choose deployment method:
echo 1. Docker Compose (Recommended)
echo 2. Traditional JAR deployment
echo.
set /p choice="Enter your choice (1 or 2): "

if "%choice%"=="1" (
    echo [INFO] Deploying with Docker Compose...
    
    REM Stop existing containers
    echo [INFO] Stopping existing containers...
    docker-compose down >nul 2>&1
    
    REM Build and start containers
    echo [INFO] Building and starting containers...
    docker-compose up -d --build
    
    REM Wait for application to start
    echo [INFO] Waiting for application to start...
    timeout /t 30 /nobreak >nul
    
    REM Check if application is running
    curl -f http://localhost:8080/actuator/health >nul 2>&1
    if %errorlevel% equ 0 (
        echo [INFO] Application is running successfully!
    ) else (
        echo [WARNING] Application might still be starting. Check logs with: docker-compose logs -f finance-app
    )
    
) else if "%choice%"=="2" (
    echo [INFO] Deploying traditionally...
    
    REM Check if Java is installed
    java -version >nul 2>&1
    if %errorlevel% neq 0 (
        echo [ERROR] Java is not installed. Please install Java 17 or higher.
        pause
        exit /b 1
    )
    
    echo [INFO] Java version check passed.
    
    REM Run the application
    echo [INFO] Starting the application...
    start /B java -jar target/finance-0.0.1-SNAPSHOT.jar --spring.profiles.active=prod > app.log 2>&1
    
    REM Wait for application to start
    echo [INFO] Waiting for application to start...
    timeout /t 30 /nobreak >nul
    
    REM Check if application is running
    curl -f http://localhost:8080/actuator/health >nul 2>&1
    if %errorlevel% equ 0 (
        echo [INFO] Application is running successfully!
        echo [INFO] Logs are available in app.log
    ) else (
        echo [WARNING] Application might still be starting. Check logs with: type app.log
    )
    
) else (
    echo [ERROR] Invalid choice. Please run the script again.
    pause
    exit /b 1
)

echo.
echo 🎉 Deployment completed!
echo.
echo 📋 Application Information:
echo    - Main Application: http://localhost:8080
echo    - Real-Time Demo: http://localhost:8080/realtime-demo.html
echo    - Health Check: http://localhost:8080/actuator/health
echo.
echo 📊 Useful Commands:
if "%choice%"=="1" (
    echo    - View logs: docker-compose logs -f finance-app
    echo    - Stop application: docker-compose down
    echo    - Restart application: docker-compose restart finance-app
) else (
    echo    - View logs: type app.log
    echo    - Stop application: taskkill /f /im java.exe
)
echo.
echo 📚 Documentation:
echo    - Deployment Guide: DEPLOYMENT.md
echo    - Real-Time Features: REAL_TIME_FEATURES.md
echo.

pause
