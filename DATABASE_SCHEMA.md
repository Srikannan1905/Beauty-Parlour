# Database Schema - Beauty Parlour Management System

## Entity Relationship Diagram (ERD)

```
┌─────────────────┐
│     USERS       │
├─────────────────┤
│ PK id           │
│    username     │◄────┐
│    email        │     │
│    password_hash│     │
│    role         │     │
│    full_name    │     │
│    phone        │     │
│    loyalty_points│    │
│    created_at   │     │
└─────────────────┘     │
         △              │
         │              │
         │              │
         ├──────────────┼─────────────┐
         │              │             │
┌────────┴────────┐     │    ┌───────┴────────┐
│ STAFF_PROFILES  │     │    │  AUDIT_LOGS    │
├─────────────────┤     │    ├────────────────┤
│ PK id           │     │    │ PK id          │
│ FK user_id      │─────┘    │ FK user_id     │
│    specialties  │          │    action      │
│    phone        │          │    entity_type │
└─────────────────┘          │    entity_id   │
         △                   │    details     │
         │                   │    ip_address  │
         │                   │    timestamp   │
         │                   └────────────────┘
         │
         │
┌────────┴────────────┐       ┌──────────────┐
│   APPOINTMENTS      │       │   SERVICES   │
├─────────────────────┤       ├──────────────┤
│ PK id               │       │ PK id        │
│ FK customer_id      │───┐   │    name      │
│ FK staff_id         │───┘   │    category  │
│ FK service_id       │───────│    description│
│    start_time       │       │    duration  │
│    end_time         │       │    price     │
│    status           │       │    image_url │
│    created_at       │       │    active    │
│    notes            │       └──────────────┘
└─────────────────────┘
         △
         │
         │
┌────────┴────────────┐       ┌──────────────┐
│    PAYMENTS         │       │    OFFERS    │
├─────────────────────┤       ├──────────────┤
│ PK id               │       │ PK id        │
│ FK appointment_id   │───┘   │    name      │
│ FK customer_id      │       │    description│
│    amount           │       │    code      │
│    payment_method   │       │    discount_type│
│    status           │       │    discount_value│
│    transaction_id   │       │    min_order_value│
│    notes            │       │    max_discount│
│    created_at       │       │    valid_from│
│    paid_at          │       │    valid_to  │
└─────────────────────┘       │    active    │
                              │    usage_limit│
                              │    used_count│
                              │    created_at│
                              └──────────────┘
```

## Table Descriptions

### USERS
Primary user table for all system users (Admin, Staff, Customers).

**Columns:**
- `id` (BIGSERIAL, PK): Unique identifier
- `username` (VARCHAR(100), UNIQUE, NOT NULL): Login username
- `email` (VARCHAR(200), UNIQUE, NOT NULL): User email
- `password_hash` (VARCHAR(200), NOT NULL): Encrypted password
- `role` (VARCHAR(50)): User role (ROLE_ADMIN, ROLE_STYLIST, ROLE_CUSTOMER)
- `full_name` (VARCHAR(200)): User's full name
- `phone` (VARCHAR(50)): Contact phone number
- `loyalty_points` (INT, DEFAULT 0): Accumulated loyalty points
- `created_at` (TIMESTAMP WITH TIME ZONE): Account creation timestamp

**Indexes:**
- Primary key on `id`
- Unique index on `username`
- Unique index on `email`

### STAFF_PROFILES
Extended profile information for staff members (beauticians).

**Columns:**
- `id` (BIGSERIAL, PK): Unique identifier
- `user_id` (BIGINT, FK → users.id, UNIQUE): Reference to user account
- `specialties` (TEXT): Staff specializations (e.g., "Haircut,Facial")
- `phone` (VARCHAR(50)): Alternative contact number

**Relationships:**
- One-to-One with USERS
- One-to-Many with APPOINTMENTS

### SERVICES
Catalog of beauty services offered.

**Columns:**
- `id` (BIGSERIAL, PK): Unique identifier
- `name` (VARCHAR(200), NOT NULL): Service name
- `category` (VARCHAR(100)): Category (Hair, Facial, Bridal, Spa, Nails, Makeup)
- `description` (TEXT): Detailed service description
- `duration_minutes` (INT, NOT NULL): Service duration in minutes
- `price_cents` (INT, NOT NULL): Price in cents
- `image_url` (TEXT): Service image URL
- `active` (BOOLEAN, DEFAULT true): Service availability status

**Indexes:**
- Primary key on `id`
- Index on `category`
- Index on `active`

### APPOINTMENTS
Booking records for customer appointments.

**Columns:**
- `id` (BIGSERIAL, PK): Unique identifier
- `customer_id` (BIGINT, FK → users.id): Reference to customer
- `staff_id` (BIGINT, FK → staff_profiles.id): Assigned staff member
- `service_id` (BIGINT, FK → services.id): Booked service
- `start_time` (TIMESTAMP WITH TIME ZONE): Appointment start time
- `end_time` (TIMESTAMP WITH TIME ZONE): Appointment end time
- `status` (VARCHAR(50)): Appointment status (PENDING, CONFIRMED, ACCEPTED, ONGOING, COMPLETED, CANCELLED, NO_SHOW)
- `created_at` (TIMESTAMP WITH TIME ZONE): Booking creation time
- `notes` (TEXT): Additional notes

**Relationships:**
- Many-to-One with USERS (customer)
- Many-to-One with STAFF_PROFILES
- Many-to-One with SERVICES
- One-to-Many with PAYMENTS

**Indexes:**
- Primary key on `id`
- Index on `customer_id`
- Index on `staff_id`
- Index on `start_time`
- Index on `status`

### PAYMENTS
Payment transactions for appointments.

**Columns:**
- `id` (BIGSERIAL, PK): Unique identifier
- `appointment_id` (BIGINT, FK → appointments.id): Related appointment
- `customer_id` (BIGINT, FK → users.id): Customer making payment
- `amount` (DECIMAL(10,2), NOT NULL): Payment amount
- `payment_method` (VARCHAR(50), NOT NULL): Payment method (CASH, CREDIT_CARD, DEBIT_CARD, ONLINE, UPI, WALLET)
- `status` (VARCHAR(50), DEFAULT 'PENDING'): Payment status (PENDING, COMPLETED, FAILED, REFUNDED, CANCELLED)
- `transaction_id` (VARCHAR(200)): Transaction reference ID
- `notes` (TEXT): Payment notes
- `created_at` (TIMESTAMP WITH TIME ZONE): Payment creation time
- `paid_at` (TIMESTAMP WITH TIME ZONE): Payment completion time

**Relationships:**
- Many-to-One with APPOINTMENTS
- Many-to-One with USERS

**Indexes:**
- Primary key on `id`
- Index on `appointment_id`
- Index on `customer_id`
- Index on `status`

### OFFERS
Discount offers and promotional codes.

**Columns:**
- `id` (BIGSERIAL, PK): Unique identifier
- `name` (VARCHAR(200), NOT NULL): Offer name
- `description` (TEXT): Offer description
- `code` (VARCHAR(50), UNIQUE, NOT NULL): Offer code for redemption
- `discount_type` (VARCHAR(50), NOT NULL): Discount type (PERCENTAGE, FIXED_AMOUNT)
- `discount_value` (DECIMAL(10,2), NOT NULL): Discount value
- `min_order_value` (DECIMAL(10,2)): Minimum order amount
- `max_discount_amount` (DECIMAL(10,2)): Maximum discount cap
- `valid_from` (TIMESTAMP WITH TIME ZONE, NOT NULL): Offer start date
- `valid_to` (TIMESTAMP WITH TIME ZONE, NOT NULL): Offer end date
- `active` (BOOLEAN, DEFAULT true): Offer availability
- `usage_limit` (INT): Maximum number of uses
- `used_count` (INT, DEFAULT 0): Current usage count
- `created_at` (TIMESTAMP WITH TIME ZONE): Offer creation time

**Indexes:**
- Primary key on `id`
- Unique index on `code`
- Index on `active`

### AUDIT_LOGS
System audit trail for tracking user actions.

**Columns:**
- `id` (BIGSERIAL, PK): Unique identifier
- `user_id` (BIGINT, FK → users.id): User who performed the action
- `action` (VARCHAR(100), NOT NULL): Action type (e.g., CREATE_APPOINTMENT, LOGIN)
- `entity_type` (VARCHAR(100), NOT NULL): Entity affected (e.g., Appointment, Payment)
- `entity_id` (BIGINT): ID of affected entity
- `details` (TEXT): Additional action details
- `ip_address` (VARCHAR(50)): User's IP address
- `timestamp` (TIMESTAMP WITH TIME ZONE): Action timestamp

**Relationships:**
- Many-to-One with USERS

**Indexes:**
- Primary key on `id`
- Index on `user_id`
- Index on `timestamp`

## Relationships Summary

1. **Users → Staff_Profiles**: One-to-One (A user can be a staff member)
2. **Users → Appointments**: One-to-Many (A customer can have multiple appointments)
3. **Staff_Profiles → Appointments**: One-to-Many (A staff member handles multiple appointments)
4. **Services → Appointments**: One-to-Many (A service can be booked multiple times)
5. **Appointments → Payments**: One-to-Many (An appointment can have multiple payment attempts)
6. **Users → Payments**: One-to-Many (A customer can make multiple payments)
7. **Users → Audit_Logs**: One-to-Many (A user's actions are logged)

## Key Design Decisions

1. **Role-Based Access**: Single users table with role column for flexibility
2. **Loyalty Points**: Integrated into users table for reward system
3. **Audit Trail**: Comprehensive logging for compliance and debugging
4. **Flexible Offers**: Support for both percentage and fixed discounts
5. **Appointment Lifecycle**: Status-based workflow for tracking
6. **Payment Methods**: Multiple payment options for customer convenience
7. **Time Zones**: Using `TIMESTAMP WITH TIME ZONE` for global support

## Data Integrity

- Foreign key constraints ensure referential integrity
- Unique constraints prevent duplicate usernames, emails, and offer codes
- NOT NULL constraints enforce required fields
- Default values for timestamps and status fields
- Indexes optimize query performance

## Sample Queries

### Get all appointments for a customer:
```sql
SELECT a.*, s.name as service_name, u.full_name as staff_name
FROM appointments a
JOIN services s ON a.service_id = s.id
JOIN staff_profiles sp ON a.staff_id = sp.id
JOIN users u ON sp.user_id = u.id
WHERE a.customer_id = ?
ORDER BY a.start_time DESC;
```

### Calculate total revenue for a date range:
```sql
SELECT SUM(amount) as total_revenue
FROM payments
WHERE status = 'COMPLETED'
  AND paid_at BETWEEN ? AND ?;
```

### Find available staff for a time slot:
```sql
SELECT sp.* FROM staff_profiles sp
WHERE sp.id NOT IN (
  SELECT DISTINCT a.staff_id
  FROM appointments a
  WHERE a.status NOT IN ('CANCELLED', 'COMPLETED')
    AND a.start_time < ?
    AND a.end_time > ?
);
```
