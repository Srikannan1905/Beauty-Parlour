# Beauty Parlour - Production Deployment Guide

This guide covers deploying the Beauty Parlour application to a production environment.

## Table of Contents
1. [Prerequisites](#prerequisites)
2. [Quick Start with Docker](#quick-start-with-docker)
3. [Manual Deployment on VM](#manual-deployment-on-vm)
4. [Database Setup](#database-setup)
5. [SSL/HTTPS Configuration](#sslhttps-configuration)
6. [Environment Variables](#environment-variables)
7. [Monitoring & Health Checks](#monitoring--health-checks)
8. [Backup & Recovery](#backup--recovery)
9. [Scaling](#scaling)
10. [Troubleshooting](#troubleshooting)

---

## Prerequisites

### Minimum Server Requirements
- **CPU**: 2 cores
- **RAM**: 2GB (4GB recommended)
- **Storage**: 20GB SSD
- **OS**: Ubuntu 22.04 LTS / Debian 11+ / CentOS 8+

### Required Software
- Java 17 (OpenJDK/Temurin)
- PostgreSQL 14+
- Nginx (for reverse proxy)
- Docker & Docker Compose (optional)

---

## Quick Start with Docker

### Step 1: Clone the Repository
```bash
git clone <repository-url>
cd beauty-parlour
```

### Step 2: Configure Environment
```bash
# Copy environment template
cp env.example .env

# Edit with your production values
nano .env
```

**Important**: Update these values in `.env`:
```
DB_PASSWORD=your_secure_database_password
JWT_SECRET=your-256-bit-secret-key-minimum-32-characters
```

### Step 3: Build and Run
```bash
# Build and start all services
docker-compose up -d --build

# Check status
docker-compose ps

# View logs
docker-compose logs -f app
```

### Step 4: Verify Deployment
```bash
# Check health endpoint
curl http://localhost:8080/actuator/health

# Expected response:
# {"status":"UP"}
```

---

## Manual Deployment on VM

### Step 1: Update System
```bash
sudo apt update && sudo apt upgrade -y
```

### Step 2: Install Java 17
```bash
# Ubuntu/Debian
sudo apt install -y openjdk-17-jdk

# Verify installation
java -version
```

### Step 3: Install PostgreSQL
```bash
# Install PostgreSQL
sudo apt install -y postgresql postgresql-contrib

# Start and enable service
sudo systemctl start postgresql
sudo systemctl enable postgresql
```

### Step 4: Configure Database
```bash
# Switch to postgres user
sudo -u postgres psql

# Create database and user
CREATE DATABASE beauty_parlour;
CREATE USER beauty WITH ENCRYPTED PASSWORD 'your_secure_password';
GRANT ALL PRIVILEGES ON DATABASE beauty_parlour TO beauty;
\q
```

### Step 5: Create Application User
```bash
# Create system user for the application
sudo useradd -r -s /bin/false beauty

# Create directories
sudo mkdir -p /opt/beauty-parlour
sudo mkdir -p /var/log/beauty-parlour

# Set ownership
sudo chown -R beauty:beauty /opt/beauty-parlour
sudo chown -R beauty:beauty /var/log/beauty-parlour
```

### Step 6: Build Application
```bash
# On your local machine or CI/CD
./mvnw clean package -DskipTests -Pprod

# Copy JAR to server
scp target/beauty-parlour-*.jar user@server:/opt/beauty-parlour/beauty-parlour.jar
```

### Step 7: Configure Systemd Service
```bash
# Copy service file
sudo cp deploy/beauty-parlour.service /etc/systemd/system/

# Edit service file with your credentials
sudo nano /etc/systemd/system/beauty-parlour.service

# Reload systemd
sudo systemctl daemon-reload

# Start and enable service
sudo systemctl start beauty-parlour
sudo systemctl enable beauty-parlour

# Check status
sudo systemctl status beauty-parlour
```

### Step 8: Install and Configure Nginx
```bash
# Install Nginx
sudo apt install -y nginx

# Copy configuration
sudo cp nginx/nginx.conf /etc/nginx/nginx.conf

# Test configuration
sudo nginx -t

# Restart Nginx
sudo systemctl restart nginx
sudo systemctl enable nginx
```

---

## Database Setup

### Initial Migration
The application uses Flyway for database migrations. Migrations run automatically on startup.

### Manual Migration (if needed)
```bash
./mvnw flyway:migrate -Dspring.profiles.active=prod
```

### Database Backup
```bash
# Create backup
pg_dump -U beauty -h localhost beauty_parlour > backup_$(date +%Y%m%d_%H%M%S).sql

# Restore backup
psql -U beauty -h localhost beauty_parlour < backup_file.sql
```

---

## SSL/HTTPS Configuration

### Option 1: Let's Encrypt (Recommended)
```bash
# Install Certbot
sudo apt install -y certbot python3-certbot-nginx

# Obtain certificate
sudo certbot --nginx -d yourdomain.com -d www.yourdomain.com

# Auto-renewal is configured automatically
# Test renewal
sudo certbot renew --dry-run
```

### Option 2: Self-Signed Certificate (Development/Testing)
```bash
# Create SSL directory
sudo mkdir -p /etc/nginx/ssl

# Generate self-signed certificate
sudo openssl req -x509 -nodes -days 365 -newkey rsa:2048 \
    -keyout /etc/nginx/ssl/privkey.pem \
    -out /etc/nginx/ssl/fullchain.pem
```

---

## Environment Variables

| Variable | Description | Required | Default |
|----------|-------------|----------|---------|
| `SPRING_PROFILES_ACTIVE` | Active profile | Yes | `prod` |
| `DATABASE_URL` | JDBC connection URL | Yes | - |
| `DATABASE_USERNAME` | Database username | Yes | - |
| `DATABASE_PASSWORD` | Database password | Yes | - |
| `JWT_SECRET` | JWT signing key (min 256 bits) | Yes | - |
| `JWT_EXPIRATION` | Token expiry (ms) | No | `86400000` |
| `PORT` | Application port | No | `8080` |
| `LOG_PATH` | Log file directory | No | `/var/log/beauty-parlour` |
| `DB_POOL_SIZE` | Database connection pool | No | `10` |

### Generating a Secure JWT Secret
```bash
# Generate a 256-bit (32 byte) secret
openssl rand -base64 32
```

---

## Monitoring & Health Checks

### Health Endpoints
| Endpoint | Description |
|----------|-------------|
| `/actuator/health` | Application health status |
| `/actuator/health/liveness` | Kubernetes liveness probe |
| `/actuator/health/readiness` | Kubernetes readiness probe |
| `/actuator/info` | Application information |
| `/actuator/metrics` | Application metrics |
| `/actuator/prometheus` | Prometheus metrics |

### Example Health Check
```bash
curl http://localhost:8080/actuator/health
```

### Prometheus Integration
Add to your `prometheus.yml`:
```yaml
scrape_configs:
  - job_name: 'beauty-parlour'
    metrics_path: '/actuator/prometheus'
    static_configs:
      - targets: ['localhost:8080']
```

### Log Monitoring
```bash
# View application logs
tail -f /var/log/beauty-parlour/application.log

# View systemd logs
journalctl -u beauty-parlour -f
```

---

## Backup & Recovery

### Automated Database Backup Script
Create `/opt/scripts/backup.sh`:
```bash
#!/bin/bash
BACKUP_DIR="/opt/backups/beauty-parlour"
TIMESTAMP=$(date +%Y%m%d_%H%M%S)
BACKUP_FILE="$BACKUP_DIR/beauty_parlour_$TIMESTAMP.sql.gz"

# Create backup directory
mkdir -p $BACKUP_DIR

# Create compressed backup
pg_dump -U beauty beauty_parlour | gzip > $BACKUP_FILE

# Remove backups older than 30 days
find $BACKUP_DIR -name "*.sql.gz" -mtime +30 -delete

echo "Backup created: $BACKUP_FILE"
```

### Schedule with Cron
```bash
# Edit crontab
crontab -e

# Add daily backup at 2 AM
0 2 * * * /opt/scripts/backup.sh >> /var/log/backup.log 2>&1
```

---

## Scaling

### Horizontal Scaling with Docker
```yaml
# docker-compose.yml
services:
  app:
    deploy:
      replicas: 3
```

### Load Balancing with Nginx
Update `nginx.conf`:
```nginx
upstream beauty_app {
    least_conn;
    server app1:8080;
    server app2:8080;
    server app3:8080;
    keepalive 32;
}
```

---

## Troubleshooting

### Application Won't Start
```bash
# Check logs
journalctl -u beauty-parlour -n 100

# Check port availability
sudo netstat -tlnp | grep 8080

# Verify database connection
psql -U beauty -h localhost -d beauty_parlour -c "SELECT 1"
```

### Database Connection Issues
```bash
# Check PostgreSQL status
sudo systemctl status postgresql

# Check PostgreSQL logs
sudo tail -f /var/log/postgresql/postgresql-*-main.log

# Test connection
psql -U beauty -h localhost -d beauty_parlour
```

### Memory Issues
```bash
# Check memory usage
free -h

# Adjust JVM memory in service file
Environment="JAVA_OPTS=-Xms256m -Xmx512m"
```

### Permission Issues
```bash
# Fix ownership
sudo chown -R beauty:beauty /opt/beauty-parlour
sudo chown -R beauty:beauty /var/log/beauty-parlour

# Fix permissions
sudo chmod 750 /opt/beauty-parlour
sudo chmod 755 /var/log/beauty-parlour
```

---

## Security Checklist

- [ ] Change default database password
- [ ] Generate secure JWT secret (256+ bits)
- [ ] Enable HTTPS with valid SSL certificate
- [ ] Configure firewall (allow only ports 80, 443, 22)
- [ ] Disable SSH password authentication
- [ ] Set up fail2ban for brute force protection
- [ ] Enable automatic security updates
- [ ] Configure log rotation
- [ ] Set up monitoring and alerting
- [ ] Regular security audits

### Firewall Configuration (UFW)
```bash
sudo ufw default deny incoming
sudo ufw default allow outgoing
sudo ufw allow ssh
sudo ufw allow http
sudo ufw allow https
sudo ufw enable
```

---

## Support

For issues or questions:
1. Check the logs first
2. Review this documentation
3. Create an issue in the repository

---

**Version**: 1.0.0  
**Last Updated**: January 2026


