-- users
CREATE TABLE users (
  id BIGSERIAL PRIMARY KEY,
  username VARCHAR(100) UNIQUE NOT NULL,
  email VARCHAR(200) UNIQUE NOT NULL,
  password_hash VARCHAR(200) NOT NULL,
  role VARCHAR(50),
  full_name VARCHAR(200),
  phone VARCHAR(50),
  loyalty_points INT NOT NULL DEFAULT 0,
  created_at TIMESTAMP WITH TIME ZONE DEFAULT now()
);

-- services
CREATE TABLE services (
  id BIGSERIAL PRIMARY KEY,
  name VARCHAR(200) NOT NULL,
  category VARCHAR(100),
  description TEXT,
  duration_minutes INT NOT NULL,
  price_cents INT NOT NULL,
  image_url TEXT,
  active BOOLEAN DEFAULT true
);

-- staff_profiles
CREATE TABLE staff_profiles (
  id BIGSERIAL PRIMARY KEY,
  user_id BIGINT UNIQUE REFERENCES users(id),
  specialties TEXT,
  phone VARCHAR(50)
);

-- appointments
CREATE TABLE appointments (
  id BIGSERIAL PRIMARY KEY,
  customer_id BIGINT REFERENCES users(id),
  staff_id BIGINT REFERENCES staff_profiles(id),
  service_id BIGINT REFERENCES services(id),
  start_time TIMESTAMP WITH TIME ZONE,
  end_time TIMESTAMP WITH TIME ZONE,
  status VARCHAR(50),
  created_at TIMESTAMP WITH TIME ZONE DEFAULT now(),
  notes TEXT
);

-- Seed admin user (password: adminpass)
-- BCrypt hash for 'adminpass'
INSERT INTO users (username, email, password_hash, role, full_name) VALUES
('admin', 'admin@parlour.local', '$2a$10$YgzNceYBC.XFamIL0oi4Gewr8Xkj.mCBkmwMtwSHlxS3DklkX8cGO', 'ROLE_ADMIN', 'Admin Manager');

-- Seed a customer (password: customer)
-- BCrypt hash for 'customer'
INSERT INTO users (username, email, password_hash, role, full_name) VALUES
('customer', 'cust@example.com', '$2a$10$r/iO1MbLSj.Nu272VEz33uSWcYVNOOMkO9QZZqCaBiSsaHCDxsD9i', 'ROLE_CUSTOMER', 'Demo Customer');

-- Seed services
INSERT INTO services (name, category, description, duration_minutes, price_cents, image_url) VALUES
('Classic Haircut', 'Haircut', 'A traditional haircut with wash and finish.', 30, 49900, ''),
('Signature Facial', 'Facial', 'Deep cleansing facial for glowing skin.', 60, 99900, '');

-- Create a stylist user & profile (password: stylistpass)
-- BCrypt hash for 'stylistpass'
INSERT INTO users (username, email, password_hash, role, full_name) VALUES
('stylist', 'stylist@parlour.local', '$2a$10$smVf8hwJz.6RFkpXowB83.gvWCmWsd7.LBjHepVkhS6r3bxRWy65y', 'ROLE_STYLIST', 'Sofia Stylist');

INSERT INTO staff_profiles (user_id, specialties, phone) VALUES
((SELECT id FROM users WHERE username='stylist'), 'Haircut,Facial', '9999999999');
