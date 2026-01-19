# Beauty Parlour Management System

A complete, production-ready Beauty Parlour Management System built with Spring Boot, PostgreSQL, JWT authentication, and Thymeleaf templates.

## 🚀 Features

### User Management
- **Three User Roles**: Admin, Beautician/Staff, Customer
- JWT-based authentication with refresh tokens
- BCrypt password hashing
- User registration and profile management
- Loyalty points system

### Appointment Management
- Customer booking with auto-staff assignment
- Date/time selection with conflict prevention
- Multiple appointment statuses: Pending → Confirmed → Accepted → Ongoing → Completed
- Reschedule and cancellation support
- Staff availability checking

### Service Management
- Categories: Hair, Facial, Bridal, Spa, Nails, Makeup
- Service pricing and duration
- Image support
- Active/inactive service toggle

### Payment Module
- Multiple payment methods: Cash, Credit Card, Debit Card, Online, UPI, Wallet
- Payment status tracking
- Mock payment processing
- Invoice generation support
- Revenue tracking and analytics

### Discount & Offers
- Percentage and fixed-amount discounts
- Minimum order value validation
- Usage limits and tracking
- Valid date range enforcement
- Automatic discount calculation

### Dashboard & Analytics
- Daily booking statistics
- Revenue reports with date ranges
- Customer analytics
- Top services tracking
- Staff schedule overview

### Additional Features
- Comprehensive audit logging
- Email notification support (configured)
- Swagger/OpenAPI documentation
- RESTful API architecture
- Form-based and JWT authentication

## 🛠️ Technology Stack

- **Backend**: Java 17, Spring Boot 3.2.0
- **Security**: Spring Security with JWT
- **Database**: PostgreSQL (Production), H2 (Development)
- **ORM**: Spring Data JPA, Hibernate
- **Migration**: Flyway
- **Frontend**: Thymeleaf, Bootstrap
- **API Documentation**: Swagger/OpenAPI (springdoc)
- **Build Tool**: Maven
- **Validation**: Jakarta Bean Validation

## 📋 Prerequisites

- Java 17 or higher
- Maven 3.6+
- PostgreSQL 12+ (for production)
- Git

## 🔧 Installation & Setup

### 1. Clone the Repository

```bash
git clone https://github.com/pravin-thangaraj-13731/beauty-parlour.git
cd beauty-parlour/beauty-parlour
```

### 2. Database Setup (Production)

Create a PostgreSQL database:

```sql
CREATE DATABASE beauty;
CREATE USER beauty WITH PASSWORD 'beauty';
GRANT ALL PRIVILEGES ON DATABASE beauty TO beauty;
```

### 3. Configuration

Update `src/main/resources/application.properties` if needed:

```properties
# Database configuration
spring.datasource.url=jdbc:postgresql://localhost:5432/beauty
spring.datasource.username=beauty
spring.datasource.password=beauty

# JWT Secret (change in production)
jwt.secret=YourSecretKeyHere
```

### 4. Build the Project

```bash
./mvnw clean install
```

### 5. Run the Application

#### Development Mode (H2 Database)

```bash
./mvnw spring-boot:run -Dspring-boot.run.profiles=dev
```

#### Production Mode (PostgreSQL)

```bash
./mvnw spring-boot:run
```

The application will start on `http://localhost:8080`

## 📊 Database Schema

The application uses Flyway for database migrations. The schema includes:

- **users**: User accounts with roles
- **staff_profiles**: Staff/Beautician information
- **services**: Beauty services catalog
- **appointments**: Booking records
- **payments**: Payment transactions
- **offers**: Discount offers and promotions
- **audit_logs**: System audit trail

Migrations are located in `src/main/resources/db/migration/`

## 🔐 Default Users

The system seeds the following default users:

| Username | Password | Role | Description |
|----------|----------|------|-------------|
| admin | adminpass | ADMIN | System administrator |
| stylist | stylistpass | STYLIST | Beautician/Staff member |
| customer | customer | CUSTOMER | Demo customer account |

## 🌐 API Endpoints

### Authentication
- `POST /api/auth/login` - User login (returns JWT token)
- `POST /api/auth/register` - Customer registration
- `POST /api/auth/refresh` - Refresh access token

### Appointments
- `POST /api/appointments` - Create appointment
- `GET /api/appointments/my-appointments` - Get customer appointments
- `GET /api/appointments/today` - Get today's appointments
- `PUT /api/appointments/{id}/status` - Update appointment status

### Payments
- `POST /api/payments` - Create payment
- `POST /api/payments/{id}/process` - Process payment
- `GET /api/payments/my-payments` - Get customer payments

### Offers
- `GET /api/offers` - Get active offers
- `POST /api/offers` - Create offer (Admin only)
- `POST /api/offers/calculate-discount` - Calculate discount

### Dashboard
- `GET /api/dashboard/admin` - Admin dashboard (Admin only)
- `GET /api/dashboard/revenue-report` - Revenue report (Admin only)

## 📚 API Documentation

Once the application is running, access the Swagger UI at:

```
http://localhost:8080/swagger-ui.html
```

OpenAPI specification:

```
http://localhost:8080/v3/api-docs
```

## 🔑 JWT Authentication

To use protected endpoints:

1. Login via `/api/auth/login` to get a JWT token
2. Include the token in subsequent requests:

```
Authorization: Bearer <your-jwt-token>
```

Token expiration:
- Access Token: 24 hours
- Refresh Token: 7 days

## 🧪 Testing

### Run Unit Tests

```bash
./mvnw test
```

### Run Integration Tests

```bash
./mvnw verify
```

## 📁 Project Structure

```
src/main/java/com/example/beauty/
├── config/              # Configuration classes
│   ├── SecurityConfig.java
│   ├── OpenApiConfig.java
│   └── WebMvcConfig.java
├── controller/          # Web controllers
│   ├── api/            # REST API controllers
│   └── [Thymeleaf controllers]
├── dto/                # Data Transfer Objects
├── model/              # JPA Entities
├── repository/         # Spring Data repositories
├── security/           # JWT security components
├── service/            # Business logic layer
└── BeautyParlourApplication.java

src/main/resources/
├── application.properties
├── application-dev.properties
├── db/migration/       # Flyway migrations
├── static/            # CSS, JS, images
└── templates/         # Thymeleaf templates
```

## 🎨 Frontend Pages

- `/` - Home page
- `/services` - Service catalog
- `/login` - Login page
- `/register` - Customer registration
- `/dashboard` - User dashboard
- `/book` - Appointment booking
- `/admin/**` - Admin pages (Admin only)
- `/staff/**` - Staff pages (Staff only)

## 🔒 Security Features

- JWT-based authentication and authorization
- BCrypt password hashing
- Role-based access control (RBAC)
- CSRF protection for web forms
- XSS protection via Thymeleaf
- SQL injection prevention via JPA
- Comprehensive audit logging

## 📧 Email Configuration

Email notifications are configured but not enabled by default. Update `application.properties`:

```properties
spring.mail.host=smtp.gmail.com
spring.mail.port=587
spring.mail.username=your-email@gmail.com
spring.mail.password=your-app-password
```

## 🐳 Docker Support (Optional)

Create a `docker-compose.yml` for easy deployment:

```yaml
version: '3.8'
services:
  postgres:
    image: postgres:15
    environment:
      POSTGRES_DB: beauty
      POSTGRES_USER: beauty
      POSTGRES_PASSWORD: beauty
    ports:
      - "5432:5432"
  
  app:
    build: .
    ports:
      - "8080:8080"
    depends_on:
      - postgres
    environment:
      SPRING_DATASOURCE_URL: jdbc:postgresql://postgres:5432/beauty
```

## 🤝 Contributing

1. Fork the repository
2. Create a feature branch
3. Commit your changes
4. Push to the branch
5. Create a Pull Request

## 📝 License

This project is licensed under the Apache License 2.0.

## 📞 Support

For support and questions:
- Email: support@beautyparlour.com
- Issues: GitHub Issues

## 🎯 Future Enhancements

- Mobile application (React Native)
- Google Calendar integration
- SMS notifications
- Inventory management
- Staff shift scheduling
- Customer feedback system
- Social media integration
- Advanced analytics dashboard
- Multi-location support

## 🙏 Acknowledgments

Built with Spring Boot, PostgreSQL, and modern web technologies.
