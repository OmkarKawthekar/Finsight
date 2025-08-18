# Personal Finance Tracker - Deployment Guide

## 🚀 Deployment Options

### 1. **Docker Deployment (Recommended)**

#### Prerequisites
- Docker installed
- Docker Compose installed

#### Quick Start with Docker Compose
```bash
# Clone the repository (if not already done)
git clone <repository-url>
cd finance

# Build and start the application
docker-compose up -d

# Check status
docker-compose ps

# View logs
docker-compose logs -f finance-app
```

#### Manual Docker Build
```bash
# Build the Docker image
docker build -t finance-tracker .

# Run with MySQL
docker run -d \
  --name finance-mysql \
  -e MYSQL_ROOT_PASSWORD=rootpassword \
  -e MYSQL_DATABASE=finance_db \
  -e MYSQL_USER=finance_user \
  -e MYSQL_PASSWORD=finance_password \
  -p 3306:3306 \
  mysql:8.0

# Run the application
docker run -d \
  --name finance-app \
  -p 8080:8080 \
  -e SPRING_DATASOURCE_URL=jdbc:mysql://host.docker.internal:3306/finance_db \
  -e SPRING_DATASOURCE_USERNAME=finance_user \
  -e SPRING_DATASOURCE_PASSWORD=finance_password \
  finance-tracker
```

### 2. **Traditional JAR Deployment**

#### Prerequisites
- Java 17 or higher
- MySQL 8.0 or higher

#### Steps
```bash
# Build the application
mvn clean package -DskipTests

# Run the JAR file
java -jar target/finance-0.0.1-SNAPSHOT.jar --spring.profiles.active=prod
```

### 3. **Cloud Deployment**

#### AWS EC2 Deployment
```bash
# Install Java 17
sudo apt update
sudo apt install openjdk-17-jdk

# Install MySQL
sudo apt install mysql-server

# Configure MySQL
sudo mysql_secure_installation

# Create database and user
mysql -u root -p
CREATE DATABASE finance_db;
CREATE USER 'finance_user'@'localhost' IDENTIFIED BY 'finance_password';
GRANT ALL PRIVILEGES ON finance_db.* TO 'finance_user'@'localhost';
FLUSH PRIVILEGES;
EXIT;

# Upload and run application
scp target/finance-0.0.1-SNAPSHOT.jar ubuntu@your-ec2-ip:/home/ubuntu/
java -jar finance-0.0.1-SNAPSHOT.jar --spring.profiles.active=prod
```

#### Heroku Deployment
```bash
# Install Heroku CLI
# Create Procfile
echo "web: java -jar target/finance-0.0.1-SNAPSHOT.jar" > Procfile

# Deploy to Heroku
heroku create your-finance-app
heroku addons:create cleardb:ignite
heroku config:set SPRING_PROFILES_ACTIVE=prod
git push heroku main
```

## 🔧 Configuration

### Environment Variables
```bash
# Database Configuration
SPRING_DATASOURCE_URL=jdbc:mysql://localhost:3306/finance_db
SPRING_DATASOURCE_USERNAME=finance_user
SPRING_DATASOURCE_PASSWORD=finance_password

# Application Configuration
SPRING_PROFILES_ACTIVE=prod
SERVER_PORT=8080

# JVM Options
JAVA_OPTS="-Xmx512m -Xms256m"
```

### Production Configuration
The application uses `application-prod.properties` for production settings:
- Optimized database connection pooling
- Reduced logging verbosity
- Performance optimizations
- Security configurations

## 📊 Monitoring and Logging

### Health Check Endpoint
```bash
curl http://localhost:8080/actuator/health
```

### Application Metrics
```bash
# Add to pom.xml for metrics
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-actuator</artifactId>
</dependency>
```

### Log Management
```bash
# View application logs
docker-compose logs -f finance-app

# Or for traditional deployment
tail -f logs/application.log
```

## 🔒 Security Considerations

### 1. **Database Security**
- Use strong passwords
- Restrict database access
- Enable SSL connections
- Regular backups

### 2. **Application Security**
- Enable HTTPS in production
- Implement proper authentication
- Use environment variables for secrets
- Regular security updates

### 3. **Network Security**
- Configure firewall rules
- Use VPN for database access
- Implement rate limiting

## 📈 Scaling

### Horizontal Scaling
```bash
# Scale the application
docker-compose up -d --scale finance-app=3

# Use load balancer (nginx)
# Add nginx configuration for load balancing
```

### Database Scaling
- Consider read replicas for heavy read workloads
- Implement database sharding for large datasets
- Use connection pooling optimization

## 🚨 Troubleshooting

### Common Issues

#### 1. **Database Connection Issues**
```bash
# Check database connectivity
mysql -h localhost -u finance_user -p finance_db

# Verify connection string
echo $SPRING_DATASOURCE_URL
```

#### 2. **Port Conflicts**
```bash
# Check if port 8080 is in use
netstat -tulpn | grep :8080

# Change port if needed
export SERVER_PORT=8081
```

#### 3. **Memory Issues**
```bash
# Increase JVM memory
export JAVA_OPTS="-Xmx1g -Xms512m"
```

#### 4. **Docker Issues**
```bash
# Clean up Docker resources
docker system prune -a

# Rebuild containers
docker-compose down
docker-compose up --build
```

## 📋 Deployment Checklist

- [ ] Database configured and accessible
- [ ] Environment variables set
- [ ] Application builds successfully
- [ ] Health check endpoint responds
- [ ] WebSocket connections work
- [ ] Real-time features functional
- [ ] Logging configured
- [ ] Monitoring set up
- [ ] Security measures implemented
- [ ] Backup strategy in place

## 🌐 Access Points

After deployment, access the application at:
- **Main Application**: `http://your-domain:8080`
- **Real-Time Demo**: `http://your-domain:8080/realtime-demo.html`
- **API Documentation**: `http://your-domain:8080/api/`

## 📞 Support

For deployment issues:
1. Check application logs
2. Verify configuration
3. Test database connectivity
4. Review security settings
5. Consult the troubleshooting section above
