#!/bin/bash

# ============================================
# Beauty Parlour - Deployment Script
# ============================================

set -e

# Colors for output
RED='\033[0;31m'
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
NC='\033[0m' # No Color

# Configuration
APP_NAME="beauty-parlour"
APP_DIR="/opt/beauty-parlour"
LOG_DIR="/var/log/beauty-parlour"
SERVICE_USER="beauty"
JAR_FILE="beauty-parlour.jar"

echo -e "${GREEN}========================================${NC}"
echo -e "${GREEN}  Beauty Parlour Deployment Script${NC}"
echo -e "${GREEN}========================================${NC}"

# Check if running as root
if [ "$EUID" -ne 0 ]; then
    echo -e "${RED}Please run as root (sudo)${NC}"
    exit 1
fi

# Function to check command exists
command_exists() {
    command -v "$1" >/dev/null 2>&1
}

# Step 1: Check prerequisites
echo -e "\n${YELLOW}Step 1: Checking prerequisites...${NC}"

if ! command_exists java; then
    echo -e "${RED}Java is not installed. Installing OpenJDK 17...${NC}"
    apt update && apt install -y openjdk-17-jdk
fi

JAVA_VERSION=$(java -version 2>&1 | head -n 1)
echo -e "${GREEN}✓ Java installed: $JAVA_VERSION${NC}"

if ! command_exists psql; then
    echo -e "${RED}PostgreSQL is not installed. Installing...${NC}"
    apt update && apt install -y postgresql postgresql-contrib
    systemctl start postgresql
    systemctl enable postgresql
fi
echo -e "${GREEN}✓ PostgreSQL installed${NC}"

# Step 2: Create user and directories
echo -e "\n${YELLOW}Step 2: Setting up directories...${NC}"

if ! id "$SERVICE_USER" &>/dev/null; then
    useradd -r -s /bin/false $SERVICE_USER
    echo -e "${GREEN}✓ Created user: $SERVICE_USER${NC}"
else
    echo -e "${GREEN}✓ User exists: $SERVICE_USER${NC}"
fi

mkdir -p $APP_DIR
mkdir -p $LOG_DIR
chown -R $SERVICE_USER:$SERVICE_USER $APP_DIR
chown -R $SERVICE_USER:$SERVICE_USER $LOG_DIR
echo -e "${GREEN}✓ Directories created${NC}"

# Step 3: Copy application JAR
echo -e "\n${YELLOW}Step 3: Deploying application...${NC}"

if [ -f "target/$JAR_FILE" ]; then
    cp "target/$JAR_FILE" "$APP_DIR/"
    echo -e "${GREEN}✓ JAR copied from target/$JAR_FILE${NC}"
elif [ -f "$JAR_FILE" ]; then
    cp "$JAR_FILE" "$APP_DIR/"
    echo -e "${GREEN}✓ JAR copied from current directory${NC}"
else
    echo -e "${RED}JAR file not found. Please build first: ./mvnw clean package -DskipTests${NC}"
    exit 1
fi

chown $SERVICE_USER:$SERVICE_USER "$APP_DIR/$JAR_FILE"

# Step 4: Install systemd service
echo -e "\n${YELLOW}Step 4: Installing systemd service...${NC}"

if [ -f "deploy/beauty-parlour.service" ]; then
    cp deploy/beauty-parlour.service /etc/systemd/system/
    systemctl daemon-reload
    echo -e "${GREEN}✓ Systemd service installed${NC}"
else
    echo -e "${YELLOW}⚠ Service file not found. Please copy manually.${NC}"
fi

# Step 5: Configure environment
echo -e "\n${YELLOW}Step 5: Environment configuration...${NC}"
echo -e "${YELLOW}Please ensure you have configured:${NC}"
echo "  - Database credentials in /etc/systemd/system/beauty-parlour.service"
echo "  - JWT_SECRET (minimum 32 characters)"
echo "  - Database 'beauty_parlour' created in PostgreSQL"

# Step 6: Start service
echo -e "\n${YELLOW}Step 6: Starting service...${NC}"
read -p "Start the service now? (y/n): " -n 1 -r
echo
if [[ $REPLY =~ ^[Yy]$ ]]; then
    systemctl start $APP_NAME
    systemctl enable $APP_NAME
    
    # Wait for startup
    echo "Waiting for application to start..."
    sleep 10
    
    # Check status
    if systemctl is-active --quiet $APP_NAME; then
        echo -e "${GREEN}✓ Service started successfully!${NC}"
        
        # Check health
        if curl -s http://localhost:8080/actuator/health | grep -q "UP"; then
            echo -e "${GREEN}✓ Health check passed!${NC}"
        else
            echo -e "${YELLOW}⚠ Health check not responding yet. Check logs.${NC}"
        fi
    else
        echo -e "${RED}✗ Service failed to start. Check logs:${NC}"
        echo "  journalctl -u $APP_NAME -n 50"
    fi
fi

echo -e "\n${GREEN}========================================${NC}"
echo -e "${GREEN}  Deployment Complete!${NC}"
echo -e "${GREEN}========================================${NC}"
echo ""
echo "Useful commands:"
echo "  - Check status:  systemctl status $APP_NAME"
echo "  - View logs:     journalctl -u $APP_NAME -f"
echo "  - Restart:       systemctl restart $APP_NAME"
echo "  - Stop:          systemctl stop $APP_NAME"
echo ""
echo "Health check: curl http://localhost:8080/actuator/health"


