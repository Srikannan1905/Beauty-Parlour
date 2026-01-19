# Build Setup Guide - Beauty Parlour Management System

This guide provides step-by-step instructions to set up and build the Beauty Parlour Management System.

## Prerequisites

Before you begin, ensure you have the following installed:

1. **Java Development Kit (JDK) 17 or higher**
   - Download from: https://adoptium.net/ or https://www.oracle.com/java/technologies/downloads/
   - Verify installation: `java -version`
   - Should output: `java version "17.x.x"` or higher

2. **Maven 3.6+ (Optional)**
   - The project includes Maven Wrapper (`mvnw`), so Maven installation is optional
   - If you want to install Maven: https://maven.apache.org/download.cgi
   - Verify: `mvn -version`

3. **PostgreSQL 12+ (for production deployment)**
   - Download from: https://www.postgresql.org/download/
   - For development, you can use H2 in-memory database (no installation needed)

4. **Git**
   - Download from: https://git-scm.com/downloads
   - Verify: `git --version`

## Setup Steps

### Step 1: Clone the Repository

```bash
git clone https://github.com/pravin-thangaraj-13731/beauty-parlour.git
cd beauty-parlour/beauty-parlour
```

### Step 2: Make Maven Wrapper Executable (Linux/Mac)

```bash
chmod +x mvnw
```

For Windows, you can use `mvnw.cmd` directly (no chmod needed).

### Step 3: Choose Your Database Configuration

#### Option A: Development Mode (H2 In-Memory Database) - Recommended for Quick Start

No additional setup required! H2 database will be created automatically in memory.

#### Option B: Production Mode (PostgreSQL)

1. **Start PostgreSQL service**
   ```bash
   # Linux/Mac
   sudo service postgresql start
   # or
   pg_ctl -D /usr/local/var/postgres start
   
   # Windows
   # Start from Services or pgAdmin
   ```

2. **Create database and user**
   ```bash
   # Connect to PostgreSQL
   psql -U postgres
   ```
   
   ```sql
   -- Run these SQL commands
   CREATE DATABASE beauty;
   CREATE USER beauty WITH PASSWORD 'beauty';
   GRANT ALL PRIVILEGES ON DATABASE beauty TO beauty;
   \q
   ```

3. **Update configuration (if needed)**
   
   Edit `src/main/resources/application.properties`:
   ```properties
   spring.datasource.url=jdbc:postgresql://localhost:5432/beauty
   spring.datasource.username=beauty
   spring.datasource.password=beauty
   ```

### Step 4: Build the Project

```bash
# Clean and compile
./mvnw clean compile

# Or build the complete package
./mvnw clean package
```

**Expected output:**
```
[INFO] BUILD SUCCESS
[INFO] Total time: XX.XXX s
```

If you see `BUILD FAILURE`, check the error messages and ensure:
- Java 17+ is installed and in your PATH
- You're in the correct directory (`beauty-parlour/beauty-parlour`)
- All dependencies can be downloaded (internet connection required)

### Step 5: Run the Application

#### For Development (H2 Database):

```bash
./mvnw spring-boot:run -Dspring-boot.run.profiles=dev
```

#### For Production (PostgreSQL):

```bash
./mvnw spring-boot:run
```

**Expected output:**
```
Started BeautyParlourApplication in X.XXX seconds
```

### Step 6: Access the Application

Once the application is running:

- **Main Application**: http://localhost:8080
- **Swagger UI (API Docs)**: http://localhost:8080/swagger-ui.html
- **H2 Console (Dev Mode Only)**: http://localhost:8080/h2-console
  - JDBC URL: `jdbc:h2:mem:beautydb`
  - Username: `sa`
  - Password: (leave empty)

## Default Login Credentials

| Username | Password     | Role     |
|----------|-------------|----------|
| admin    | adminpass   | ADMIN    |
| stylist  | stylistpass | STYLIST  |
| customer | customer    | CUSTOMER |

## Common Build Issues and Solutions

### Issue 1: "Permission denied" when running mvnw

**Solution:**
```bash
chmod +x mvnw
```

### Issue 2: "JAVA_HOME not set"

**Solution:**
```bash
# Linux/Mac
export JAVA_HOME=/path/to/jdk17
export PATH=$JAVA_HOME/bin:$PATH

# Windows (Command Prompt)
set JAVA_HOME=C:\Path\To\JDK17
set PATH=%JAVA_HOME%\bin;%PATH%

# Windows (PowerShell)
$env:JAVA_HOME="C:\Path\To\JDK17"
$env:PATH="$env:JAVA_HOME\bin;$env:PATH"
```

### Issue 3: "Could not resolve dependencies"

**Solution:**
- Check internet connection
- Try with Maven proxy settings if behind corporate firewall
- Delete Maven cache and retry:
  ```bash
  rm -rf ~/.m2/repository
  ./mvnw clean install
  ```

### Issue 4: Port 8080 already in use

**Solution:**
Change the port in `application.properties`:
```properties
server.port=8081
```

Or stop the process using port 8080:
```bash
# Linux/Mac
lsof -ti:8080 | xargs kill -9

# Windows
netstat -ano | findstr :8080
taskkill /PID <PID> /F
```

### Issue 5: PostgreSQL connection refused

**Solution:**
- Verify PostgreSQL is running
- Check connection details in `application.properties`
- Ensure database and user exist
- Try connecting with psql first: `psql -U beauty -d beauty -h localhost`

## Build Commands Reference

### Essential Commands

```bash
# Clean build artifacts
./mvnw clean

# Compile source code
./mvnw compile

# Run tests
./mvnw test

# Package as JAR (includes tests)
./mvnw package

# Install to local Maven repository
./mvnw install

# Skip tests during build
./mvnw clean install -DskipTests

# Run application
./mvnw spring-boot:run

# Run with specific profile
./mvnw spring-boot:run -Dspring-boot.run.profiles=dev
```

### Advanced Commands

```bash
# Run specific test class
./mvnw test -Dtest=BeautyParlourApplicationTests

# Generate dependencies tree
./mvnw dependency:tree

# Check for dependency updates
./mvnw versions:display-dependency-updates

# Run with debug mode
./mvnw spring-boot:run -Dspring-boot.run.jvmArguments="-Xdebug -Xrunjdwp:transport=dt_socket,server=y,suspend=n,address=5005"
```

## IDE Setup

### IntelliJ IDEA

1. Open IntelliJ IDEA
2. Click "Open" and select the `beauty-parlour/beauty-parlour` folder
3. IntelliJ will auto-detect Maven and import dependencies
4. Wait for indexing to complete
5. Right-click on `BeautyParlourApplication.java` → Run

### Eclipse

1. Open Eclipse
2. File → Import → Maven → Existing Maven Projects
3. Select the `beauty-parlour/beauty-parlour` folder
4. Click Finish
5. Right-click on project → Run As → Spring Boot App

### VS Code

1. Install Java Extension Pack
2. Install Spring Boot Extension Pack
3. Open the `beauty-parlour/beauty-parlour` folder
4. VS Code will auto-detect Maven
5. Press F5 to run

## Project Structure

```
beauty-parlour/
└── beauty-parlour/           # Main project directory
    ├── src/
    │   ├── main/
    │   │   ├── java/
    │   │   │   └── com/example/beauty/
    │   │   │       ├── config/          # Configuration classes
    │   │   │       ├── controller/      # REST controllers
    │   │   │       │   └── api/        # API controllers
    │   │   │       ├── dto/            # Data Transfer Objects
    │   │   │       ├── model/          # JPA Entities
    │   │   │       ├── repository/     # Data repositories
    │   │   │       ├── security/       # Security components
    │   │   │       └── service/        # Business logic
    │   │   └── resources/
    │   │       ├── application.properties
    │   │       ├── application-dev.properties
    │   │       ├── db/migration/       # Flyway SQL scripts
    │   │       ├── static/            # CSS, JS, images
    │   │       └── templates/         # Thymeleaf templates
    │   └── test/
    │       └── java/                  # Test classes
    ├── mvnw                          # Maven wrapper (Linux/Mac)
    ├── mvnw.cmd                      # Maven wrapper (Windows)
    ├── pom.xml                       # Maven configuration
    └── README.md                     # Project documentation
```

## Next Steps

After successful build and run:

1. **Explore the API**: Open http://localhost:8080/swagger-ui.html
2. **Test endpoints**: Import `Beauty_Parlour_API.postman_collection.json` into Postman
3. **Read documentation**: Check `README.md`, `DATABASE_SCHEMA.md`, and `IMPLEMENTATION_SUMMARY.md`
4. **Login**: Use default credentials to test the system
5. **Create appointments**: Test the booking workflow
6. **Process payments**: Test payment and loyalty points

## Support

If you encounter issues:

1. Check this guide for common solutions
2. Review error messages in console output
3. Check application logs
4. Verify all prerequisites are installed correctly
5. Ensure you're using Java 17 or higher

## Production Deployment

For production deployment:

1. Update `application.properties` with production database credentials
2. Change JWT secret to a strong random value
3. Configure SMTP settings for email notifications
4. Enable SSL/TLS
5. Set up proper logging configuration
6. Build the JAR: `./mvnw clean package -DskipTests`
7. Run: `java -jar target/beauty-parlour-0.1.0.jar`

Or deploy to cloud platforms:
- **Heroku**: Use Heroku PostgreSQL add-on
- **AWS**: Deploy to Elastic Beanstalk with RDS
- **Docker**: Create Dockerfile and deploy to any container platform

---

**Quick Start Summary:**

```bash
# 1. Clone
git clone https://github.com/pravin-thangaraj-13731/beauty-parlour.git
cd beauty-parlour/beauty-parlour

# 2. Make executable (Linux/Mac)
chmod +x mvnw

# 3. Build
./mvnw clean install

# 4. Run (Development mode)
./mvnw spring-boot:run -Dspring-boot.run.profiles=dev

# 5. Access
# http://localhost:8080
# http://localhost:8080/swagger-ui.html
```

That's it! Your Beauty Parlour Management System is now running.
