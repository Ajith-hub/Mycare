# User Management API

A comprehensive Spring Boot application for user management with registration, authentication, and admin operations.

## Features

- ✅ User Registration with unique email validation
- ✅ IP Address and Country detection using external APIs
- ✅ User Authentication and Login
- ✅ Basic Authentication Security
- ✅ Admin-only endpoints for user management
- ✅ User deletion by email (Admin only)
- ✅ Comprehensive JUnit test coverage
- ✅ Cucumber BDD tests for API endpoints
- ✅ Docker support for containerization
- ✅ H2 in-memory database for development
- ✅ Global exception handling
- ✅ Input validation

## Technology Stack

- **Java 17**
- **Spring Boot 3.2.0**
- **Spring Security** for authentication and authorization
- **Spring Data JPA** for data persistence
- **H2 Database** for development and testing
- **WebClient** for external API calls
- **JUnit 5** for unit testing
- **Cucumber** for BDD testing
- **Docker** for containerization
- **Maven** for dependency management

## API Endpoints

### Public Endpoints

| Method | Endpoint | Description |
|--------|----------|-------------|
| POST | `/api/users/register` | Register a new user |
| POST | `/api/users/login` | Authenticate user |

### Admin Only Endpoints

| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/api/users` | Get all users |
| DELETE | `/api/users/{email}` | Delete user by email |

### Development Endpoints

| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/h2-console` | H2 Database Console |

## User Registration Request

```json
{
  "name": "John Doe",
  "email": "john.doe@example.com",
  "password": "password123",
  "gender": "MALE"
}
```

## User Login Request

```json
{
  "email": "john.doe@example.com",
  "password": "password123"
}
```

## User Response

```json
{
  "id": 1,
  "name": "John Doe",
  "email": "john.doe@example.com",
  "gender": "MALE",
  "ipAddress": "203.0.113.1",
  "country": "United States",
  "role": "USER",
  "createdAt": "2023-12-01T10:30:00"
}
```

## Prerequisites

- Java 17 or higher
- Maven 3.6 or higher
- Docker (optional, for containerization)

## Getting Started

### 1. Clone the Repository

```bash
git clone <repository-url>
cd user-management
```

### 2. Build the Application

```bash
mvn clean compile
```

### 3. Run Tests

```bash
# Run unit tests
mvn test

# Run specific test class
mvn test -Dtest=UserServiceTest

# Run Cucumber tests
mvn test -Dtest=CucumberTestRunner
```

### 4. Run the Application

```bash
mvn spring-boot:run
```

The application will start on `http://localhost:8080`

### 5. Access H2 Console (Development)

- URL: `http://localhost:8080/h2-console`
- JDBC URL: `jdbc:h2:mem:testdb`
- Username: `sa`
- Password: (leave empty)

## Docker Deployment

### Build and Run with Docker

```bash
# Build the Docker image
docker build -t user-management-api .

# Run the container
docker run -p 8080:8080 user-management-api
```

### Using Docker Compose

```bash
# Start the application
docker-compose up -d

# Stop the application
docker-compose down

# View logs
docker-compose logs -f
```

## Authentication

The application uses Basic Authentication for admin endpoints.

### Default Admin Credentials

- **Username:** `admin`
- **Password:** `admin123`

### Example API Calls

#### Register a User

```bash
curl -X POST http://localhost:8080/api/users/register \
  -H "Content-Type: application/json" \
  -d '{
    "name": "John Doe",
    "email": "john.doe@example.com",
    "password": "password123",
    "gender": "MALE"
  }'
```

#### Login User

```bash
curl -X POST http://localhost:8080/api/users/login \
  -H "Content-Type: application/json" \
  -d '{
    "email": "john.doe@example.com",
    "password": "password123"
  }'
```

#### Get All Users (Admin Only)

```bash
curl -X GET http://localhost:8080/api/users \
  -u admin:admin123
```

#### Delete User (Admin Only)

```bash
curl -X DELETE http://localhost:8080/api/users/john.doe@example.com \
  -u admin:admin123
```

## External API Integration

The application integrates with external APIs to enhance user data:

- **IP Address Detection:** Uses `https://api.ipify.org/` to get the user's IP address
- **Country Detection:** Uses `http://ip-api.com/` to determine the country based on IP address

## Testing

### Unit Tests

The application includes comprehensive unit tests for the service layer:

```bash
mvn test -Dtest=UserServiceTest
```

### Integration Tests with Cucumber

BDD tests are implemented using Cucumber:

```bash
mvn test -Dtest=CucumberTestRunner
```

Test reports are generated in `target/cucumber-reports/`

### Test Coverage

- Service layer methods
- Exception handling
- Validation scenarios
- Authentication and authorization
- API endpoint functionality

## Configuration

### Application Properties

Key configuration properties in `application.properties`:

```properties
# Server Configuration
server.port=8080

# Database Configuration
spring.datasource.url=jdbc:h2:mem:testdb
spring.jpa.hibernate.ddl-auto=update

# Security Configuration
spring.security.user.name=admin
spring.security.user.password=admin123
spring.security.user.roles=ADMIN
```

### Profiles

- **Default:** Uses H2 in-memory database
- **Test:** Optimized for testing with minimal logging
- **Docker:** Configuration for containerized deployment

## Error Handling

The application provides comprehensive error handling:

- **400 Bad Request:** Validation errors, duplicate email
- **401 Unauthorized:** Invalid credentials, missing authentication
- **403 Forbidden:** Insufficient permissions
- **404 Not Found:** User not found
- **500 Internal Server Error:** Unexpected errors

## Security Features

- Password encryption using BCrypt
- Basic Authentication for admin endpoints
- Role-based access control (USER, ADMIN)
- Input validation and sanitization
- Secure headers configuration

## Database Schema

### Users Table

| Column | Type | Constraints |
|--------|------|-------------|
| id | BIGINT | Primary Key, Auto Increment |
| name | VARCHAR(255) | Not Null |
| email | VARCHAR(255) | Not Null, Unique |
| password | VARCHAR(255) | Not Null |
| gender | VARCHAR(10) | Not Null |
| ip_address | VARCHAR(45) | |
| country | VARCHAR(100) | |
| role | VARCHAR(10) | Not Null, Default: USER |
| created_at | TIMESTAMP | Not Null, Auto Generated |

## Contributing

1. Fork the repository
2. Create a feature branch
3. Make your changes
4. Add tests for new functionality
5. Ensure all tests pass
6. Submit a pull request

## License

This project is licensed under the MIT License.

## Support

For support and questions, please create an issue in the repository.