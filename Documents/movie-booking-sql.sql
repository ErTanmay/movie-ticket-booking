-- Create Database
CREATE DATABASE movie_booking;

-- Connect to database
\c movie_booking;

-- Tables will be auto-created by Hibernate, but here's the schema for reference:

-- Users Table
CREATE TABLE IF NOT EXISTS users (
    id BIGSERIAL PRIMARY KEY,
    username VARCHAR(255) UNIQUE NOT NULL,
    email VARCHAR(255) UNIQUE NOT NULL,
    password VARCHAR(255) NOT NULL,
    role VARCHAR(50) NOT NULL,
    total_spent DECIMAL(10,2) DEFAULT 0.00
);

-- Movies Table
CREATE TABLE IF NOT EXISTS movies (
    id BIGSERIAL PRIMARY KEY,
    title VARCHAR(255) NOT NULL,
    description TEXT,
    genre VARCHAR(100),
    duration_minutes INTEGER
);

-- Shows Table
CREATE TABLE IF NOT EXISTS shows (
    id BIGSERIAL PRIMARY KEY,
    movie_id BIGINT NOT NULL REFERENCES movies(id) ON DELETE CASCADE,
    show_time TIMESTAMP NOT NULL,
    total_seats INTEGER NOT NULL,
    available_seats INTEGER NOT NULL,
    price_per_seat DECIMAL(10,2) NOT NULL,
    version BIGINT DEFAULT 0
);

-- Promo Codes Table
CREATE TABLE IF NOT EXISTS promo_codes (
    id BIGSERIAL PRIMARY KEY,
    code VARCHAR(50) UNIQUE NOT NULL,
    type VARCHAR(50) NOT NULL,
    discount_value DECIMAL(10,2) NOT NULL,
    expiry_date TIMESTAMP NOT NULL,
    is_active BOOLEAN DEFAULT TRUE
);

-- Bookings Table
CREATE TABLE IF NOT EXISTS bookings (
    id BIGSERIAL PRIMARY KEY,
    user_id BIGINT NOT NULL REFERENCES users(id),
    show_id BIGINT NOT NULL REFERENCES shows(id),
    seats_booked INTEGER NOT NULL,
    total_amount DECIMAL(10,2) NOT NULL,
    promo_code_id BIGINT REFERENCES promo_codes(id),
    booking_time TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

-- Create Indexes for Performance
CREATE INDEX idx_shows_movie_id ON shows(movie_id);
CREATE INDEX idx_shows_show_time ON shows(show_time);
CREATE INDEX idx_bookings_user_id ON bookings(user_id);
CREATE INDEX idx_bookings_show_id ON bookings(show_id);
CREATE INDEX idx_promo_codes_code ON promo_codes(code);

-- Sample Data Script (Run after application starts to avoid conflicts with Hibernate)

-- Insert Admin User (password: admin123)
-- Password is BCrypt encoded
INSERT INTO users (username, email, password, role, total_spent) VALUES
('admin', 'admin@moviebooking.com', '$2a$10$XYZ...', 'ADMIN', 0.00);

-- Insert Sample Movies
INSERT INTO movies (title, description, genre, duration_minutes) VALUES
('The Matrix', 'A computer hacker learns about the true nature of reality', 'Sci-Fi', 136),
('Inception', 'A thief who steals corporate secrets through dream-sharing technology', 'Sci-Fi', 148),
('The Dark Knight', 'Batman faces the Joker in Gotham City', 'Action', 152),
('Interstellar', 'A team of explorers travel through a wormhole in space', 'Sci-Fi', 169),
('Pulp Fiction', 'Various interconnected stories of criminals in Los Angeles', 'Crime', 154);

-- Insert Sample Shows (adjust dates to future dates)
INSERT INTO shows (movie_id, show_time, total_seats, available_seats, price_per_seat) VALUES
(1, '2025-11-15 18:00:00', 100, 100, 250.00),
(1, '2025-11-15 21:00:00', 100, 100, 250.00),
(2, '2025-11-16 19:00:00', 150, 150, 300.00),
(3, '2025-11-16 20:00:00', 120, 120, 280.00),
(4, '2025-11-17 18:30:00', 100, 100, 320.00),
(5, '2025-11-17 21:30:00', 80, 80, 200.00);

-- Insert Sample Promo Codes
INSERT INTO promo_codes (code, type, discount_value, expiry_date, is_active) VALUES
('FREESEAT', 'FREE_SEAT', 0, '2025-12-31 23:59:59', TRUE),
('DISCOUNT250', 'FLAT_DISCOUNT', 250.00, '2025-12-31 23:59:59', TRUE),
('WELCOME50', 'FLAT_DISCOUNT', 50.00, '2025-11-30 23:59:59', TRUE);

-- Query to check seat availability
SELECT 
    m.title,
    s.show_time,
    s.available_seats,
    s.total_seats,
    s.price_per_seat
FROM shows s
JOIN movies m ON s.movie_id = m.id
WHERE s.show_time > CURRENT_TIMESTAMP
ORDER BY s.show_time;

-- Query to check user eligibility for promo
SELECT 
    u.username,
    COUNT(b.id) as total_bookings,
    u.total_spent,
    CASE 
        WHEN COUNT(b.id) > 5 OR u.total_spent > 1500 THEN 'Eligible'
        ELSE 'Not Eligible'
    END as promo_eligibility
FROM users u
LEFT JOIN bookings b ON u.id = b.user_id
WHERE u.role = 'CUSTOMER'
GROUP BY u.id, u.username, u.total_spent;

-- Query to view booking statistics
SELECT 
    u.username,
    COUNT(b.id) as total_bookings,
    SUM(b.seats_booked) as total_seats,
    SUM(b.total_amount) as total_spent,
    COUNT(CASE WHEN b.promo_code_id IS NOT NULL THEN 1 END) as bookings_with_promo
FROM users u
LEFT JOIN bookings b ON u.id = b.user_id
GROUP BY u.id, u.username
ORDER BY total_spent DESC;