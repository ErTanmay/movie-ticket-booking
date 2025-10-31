# Movie Ticket Booking System

A production-ready movie ticket booking system built with Spring Boot, featuring role-based access control, concurrent booking handling, and a sophisticated promotion system.

## 🚀 Features

### Core Functionality
- ✅ **User Authentication & Authorization** - JWT-based authentication with RBAC
- ✅ **Movie Management** - Admin can create, update, delete, and view movies
- ✅ **Show Management** - Admin can manage show timings and seat availability
- ✅ **Ticket Booking** - Customers can book multiple seats with real-time availability
- ✅ **Promotion System** - Automatic eligibility and promo code validation
- ✅ **Concurrency Safety** - Pessimistic locking prevents double booking
- ✅ **Comprehensive Error Handling** - Global exception handler with detailed error messages

### Security Features
- JWT token-based authentication (24-hour expiration)
- BCrypt password hashing
- Role-based access control (ADMIN, CUSTOMER)
- Method-level security with @PreAuthorize
- CORS configuration for API access

### Technical Highlights
- **Pessimistic Locking** - Prevents race conditions during booking
- **Transaction Management** - SERIALIZABLE isolation for bookings
- **Optimistic Locking** - Version control for show entities
- **Clean Architecture** - Layered design with clear separation of concerns
- **Comprehensive Validation** - Bean validation with custom error messages

## 📋 Prerequisites

- Java 21
- Maven 3.6+
- PostgreSQL 12+
- IDE Eclipse
- Postman (for API testing)

## 🛠️ Setup Instructions

### 1. Database Setup

```bash
# Install PostgreSQL and create database
psql -U postgres

CREATE DATABASE movie_booking;
\q
```

### 2. Configure Application

Edit `src/main/resources/application.properties`:

```properties
spring.datasource.url=jdbc:postgresql://localhost:5432/movie_booking
spring.datasource.username=YOUR_DB_USERNAME
spring.datasource.password=YOUR_DB_PASSWORD

# JWT Secret (change in production)
jwt.secret=YourVerySecretKeyThatShouldBe256BitsLongForHS256Algorithm
```

### 3. Build and Run

```bash
# Clone the repository
git clone <repository-url>
cd movie-ticket-booking

# Build the project
mvn clean install

# Run the application
mvn spring-boot:run
```

The application will start on `http://localhost:8080`

### 4. Create Admin User

Run this SQL after the application starts (tables auto-created by Hibernate):

```sql
-- Password: admin123
INSERT INTO users (username, email, password, role, total_spent) VALUES
('admin', 'admin@moviebooking.com', 
 '$2a$10$XYZ...', -- Use BCrypt to encode "admin123"
 'ADMIN', 0.00);
```

Or register an admin user via API and manually change role in database.

## 📚 API Documentation

### Base URL
```
http://localhost:8080/api
```

### Authentication Endpoints

#### Register Customer
```http
POST /auth/register
Content-Type: application/json

{
  "username": "john_doe",
  "email": "john@example.com",
  "password": "password123"
}
```

#### Login
```http
POST /auth/login
Content-Type: application/json

{
  "username": "john_doe",
  "password": "password123"
}
```

**Response:**
```json
{
  "token": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
  "username": "john_doe",
  "email": "john@example.com",
  "role": "CUSTOMER"
}
```

### Movie Endpoints (Public)

#### Search Movies
```http
GET /movies?keyword=matrix
```

#### Get Movie by ID
```http
GET /movies/{id}
```

#### Get Shows for Movie
```http
GET /movies/{id}/shows
```

### Admin Endpoints (Require ADMIN role)

#### Create Movie
```http
POST /admin/movies
Authorization: Bearer {token}
Content-Type: application/json

{
  "title": "The Matrix",
  "description": "A computer hacker learns about reality",
  "genre": "Sci-Fi",
  "durationMinutes": 136
}
```

#### Create Show
```http
POST /admin/shows
Authorization: Bearer {token}
Content-Type: application/json

{
  "movieId": 1,
  "showTime": "2025-11-20T18:00:00",
  "totalSeats": 100,
  "pricePerSeat": 250.00
}
```

#### View All Bookings
```http
GET /admin/bookings
Authorization: Bearer {token}
```

### Customer Endpoints (Require CUSTOMER role)

#### Book Tickets
```http
POST /bookings
Authorization: Bearer {token}
Content-Type: application/json

{
  "showId": 1,
  "seatsToBook": 3,
  "promoCode": "DISCOUNT250"  // Optional
}
```

#### Get My Bookings
```http
GET /bookings/my
Authorization: Bearer {token}
```

#### Check Promo Eligibility
```http
GET /promotions/eligible
Authorization: Bearer {token}
```

## 🎟️ Promotion System

### Eligibility Criteria
A customer is eligible for promotions if they have:
- **More than 5 bookings** OR
- **Spent more than ₹1500**

### Promo Types

1. **FREE_SEAT** - One seat free
2. **FLAT_DISCOUNT** - Flat ₹250 discount

### Sample Promo Codes

```sql
INSERT INTO promo_codes (code, type, discount_value, expiry_date, is_active) VALUES
('FREESEAT', 'FREE_SEAT', 0, '2025-12-31 23:59:59', TRUE),
('DISCOUNT250', 'FLAT_DISCOUNT', 250.00, '2025-12-31 23:59:59', TRUE);
```

## 🔒 Concurrency Control

### How It Works

The system prevents double booking using **pessimistic locking**:

1. **Acquire Lock**: When a booking starts, the Show entity is locked
2. **Check Availability**: Verify seats are available
3. **Validate Promo**: Check promo code and user eligibility
4. **Update Seats**: Decrement available seats
5. **Create Booking**: Save booking record
6. **Update User Stats**: Update total spent
7. **Release Lock**: Commit transaction

```java
@Lock(LockModeType.PESSIMISTIC_WRITE)
@Query("SELECT s FROM Show s WHERE s.id = :id")
Optional<Show> findByIdForUpdate(Long id);
```

### Transaction Isolation

```java
@Transactional(isolation = Isolation.SERIALIZABLE)
public BookingResponseDTO createBooking(BookingRequestDTO request) {
    // Booking logic
}
```

## 🧪 Testing

### Unit Testing with JUnit

```java
@Test
void testConcurrentBooking() {
    // Test concurrent booking scenarios
}
```

### Testing Concurrent Bookings

Use JMeter or write a test script:

```java
ExecutorService executor = Executors.newFixedThreadPool(10);
for (int i = 0; i < 10; i++) {
    executor.submit(() -> {
        bookingService.createBooking(request);
    });
}
```

### Postman Collection

Import the provided `postman_collection.json` for complete API testing.

## 📊 Database Schema

```
users
├── id (PK)
├── username (UNIQUE)
├── email (UNIQUE)
├── password
├── role (ADMIN, CUSTOMER)
└── total_spent

movies
├── id (PK)
├── title
├── description
├── genre
└── duration_minutes

shows
├── id (PK)
├── movie_id (FK)
├── show_time
├── total_seats
├── available_seats
├── price_per_seat
└── version (optimistic lock)

bookings
├── id (PK)
├── user_id (FK)
├── show_id (FK)
├── seats_booked
├── total_amount
├── promo_code_id (FK, nullable)
└── booking_time

promo_codes
├── id (PK)
├── code (UNIQUE)
├── type (FREE_SEAT, FLAT_DISCOUNT)
├── discount_value
├── expiry_date
└── is_active
```

## 🎯 Project Structure

```
src/main/java/com/moviebooking/
├── config/
│   └── SecurityConfig.java
├── controller/
│   ├── AuthController.java
│   ├── MovieController.java
│   ├── AdminController.java
│   ├── BookingController.java
│   └── PromotionController.java
├── dto/
│   ├── AuthRequestDTO.java
│   ├── BookingRequestDTO.java
│   └── ...
├── entity/
│   ├── User.java
│   ├── Movie.java
│   ├── Show.java
│   ├── Booking.java
│   └── PromoCode.java
├── repository/
│   ├── UserRepository.java
│   ├── MovieRepository.java
│   └── ...
├── security/
│   ├── JwtService.java
│   ├── JwtAuthenticationFilter.java
│   └── UserDetailsServiceImpl.java
├── service/
│   ├── AuthService.java
│   ├── MovieService.java
│   ├── ShowService.java
│   └── BookingService.java
├── exception/
│   ├── GlobalExceptionHandler.java
│   └── ... (custom exceptions)
└── MovieTicketBookingApplication.java
```

## 🔐 Security Best Practices

1. **Never commit sensitive data** - Use environment variables for secrets
2. **Change JWT secret** - Use a strong, random secret in production
3. **Enable HTTPS** - Use SSL/TLS in production
4. **Rate limiting** - Add rate limiting for API endpoints
5. **Input validation** - All inputs are validated using Bean Validation

## 🚀 Deployment

### Docker Deployment

```dockerfile
FROM openjdk:17-jdk-slim
WORKDIR /app
COPY target/*.jar app.jar
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]
```

```bash
docker build -t movie-booking-system .
docker run -p 8080:8080 movie-booking-system
```

### Production Checklist

- [ ] Change JWT secret key
- [ ] Enable HTTPS
- [ ] Configure database connection pooling
- [ ] Set up logging (ELK stack)
- [ ] Enable monitoring (Prometheus, Grafana)
- [ ] Configure backup strategy
- [ ] Set up CI/CD pipeline
- [ ] Add rate limiting
- [ ] Enable caching (Redis)

## 📝 License

This project is licensed under the MIT License.

## 👥 Contributors

Your Name - Initial work

## 🙏 Acknowledgments

- Spring Boot Documentation
- Baeldung Tutorials
- Stack Overflow Community