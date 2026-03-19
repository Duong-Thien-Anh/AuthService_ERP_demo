# AuthERP-Service

A comprehensive JWT-based Authentication Service for the ERP system built with Spring Boot 4.0.3.

## Features

- **JWT Authentication**: Secure token-based authentication
- **Refresh Token Management**: Long-lived tokens for session renewal
- **Role-Based Access Control**: ADMIN, USER, and MODERATOR roles
- **Audit Logging**: Track all authentication events
- **PostgreSQL Database**: Persistent data storage
- **Swagger/OpenAPI**: Interactive API documentation
- **Docker Support**: Easy deployment with Docker and docker-compose
- **Multi-Profile Configuration**: Dev, Docker, and Production profiles

## Architecture

### Project Structure

```
src/
├── main/
│   ├── java/vn/aerp/autherpservice/
│   │   ├── config/          # Spring Security and Swagger configuration
│   │   ├── controller/      # REST API endpoints
│   │   ├── service/         # Business logic
│   │   ├── repository/      # Data access layer
│   │   ├── model/           # JPA entities
│   │   ├── dto/             # Request/Response DTOs
│   │   ├── security/        # JWT and security utilities
│   │   └── exception/       # Custom exceptions and handlers
│   └── resources/           # Configuration files
├── test/                    # Test classes
```

### Database Schema

**Users Table**
- id, username, email, password, firstName, lastName
- enabled, isAccountNonExpired, isAccountNonLocked, isCredentialsNonExpired
- createdAt, updatedAt, lastLogin

**Roles Table**
- id, name, description, createdAt

**User-Roles Mapping**
- user_id, role_id

**Refresh Tokens Table**
- id, token, user_id, expiryDate, revoked, createdAt

**Audit Logs Table**
- id, userId, username, action, status, ipAddress, userAgent, details, createdAt

## API Endpoints

### Authentication Endpoints

#### 1. Login
```bash
POST /api/auth/login
Content-Type: application/json

{
  "username": "user@example.com",
  "password": "password123"
}
```

Response:
```json
{
  "accessToken": "eyJhbGciOiJIUzUxMiJ9...",
  "refreshToken": "eyJhbGciOiJIUzUxMiJ9...",
  "tokenType": "Bearer",
  "expiresIn": 86400000,
  "user": {
    "id": 1,
    "username": "user",
    "email": "user@example.com",
    "roles": ["ROLE_USER"],
    "createdAt": 1234567890
  }
}
```

#### 2. Register
```bash
POST /api/auth/register
Content-Type: application/json

{
  "username": "newuser",
  "email": "newuser@example.com",
  "password": "password123",
  "firstName": "John",
  "lastName": "Doe"
}
```

#### 3. Refresh Token
```bash
POST /api/auth/refresh
Content-Type: application/json

{
  "refreshToken": "eyJhbGciOiJIUzUxMiJ9..."
}
```

#### 4. Get Current User
```bash
GET /api/auth/me
Authorization: Bearer <accessToken>
```

#### 5. Validate Token
```bash
GET /api/auth/validate
Authorization: Bearer <accessToken>
```

#### 6. Logout
```bash
POST /api/auth/logout?username=user
Authorization: Bearer <accessToken>
```

## Configuration

### Environment Variables

**Development (.application-dev.yml)**
```yaml
spring:
  datasource:
    url: jdbc:postgresql://localhost:5432/auth_db_dev
    username: postgres
    password: postgres
```

**Docker (.application-docker.yml)**
```yaml
DB_HOST: postgres-db
DB_PORT: 5432
DB_NAME: auth_db_docker
JWT_SECRET: docker-jwt-secret
```

**Production (.application-prod.yml)**
```yaml
DB_HOST: ${DB_HOST}
DB_USER: ${DB_USER}
DB_PASSWORD: ${DB_PASSWORD}
JWT_SECRET: ${JWT_SECRET}
```

## Installation & Setup

### Prerequisites
- Java 17+
- Maven 3.9+
- PostgreSQL 12+
- Docker & Docker Compose (for containerized setup)

### Local Development Setup

1. **Clone the repository**
```bash
cd AuthERP-Service
```

2. **Create PostgreSQL database**
```sql
CREATE DATABASE auth_db_dev;
```

3. **Update application-dev.yml** with your database credentials

4. **Build the project**
```bash
mvn clean install
```

5. **Run the application**
```bash
mvn spring-boot:run -Dspring-boot.run.arguments="--spring.profiles.active=dev"
```

The service will start on `http://localhost:8081`

### Docker Deployment

1. **Build and start with docker-compose**
```bash
docker-compose up --build
```

2. **Access the service**
- API: `http://localhost:8081`
- Swagger UI: `http://localhost:8081/swagger-ui.html`

3. **Stop the service**
```bash
docker-compose down
```

## JWT Token Details

### Access Token
- **Expiration**: 24 hours (configurable via `app.jwt.expiration`)
- **Algorithm**: HS512
- **Contains**: Username claim

### Refresh Token
- **Expiration**: 7 days (configurable via `app.jwt.refresh-expiration`)
- **Algorithm**: HS512
- **Can be revoked**: Yes

## Security Features

- **BCrypt Password Encryption**: Industry-standard password hashing
- **JWT with HS512**: Secure token signing
- **CORS Support**: Configurable cross-origin requests
- **Role-Based Access Control**: Annotation-based authorization
- **Audit Logging**: Track all authentication events
- **Token Validation**: Signature and expiration validation
- **Stateless Authentication**: No session storage required

## Default Credentials (Docker)

**Admin User**
- Username: `admin`
- Password: `admin123`
- Email: `admin@erp.com`
- Role: `ROLE_ADMIN`

## Testing

### Run Tests
```bash
mvn test
```

### Test Classes
- `AuthControllerTest`: Tests authentication endpoints
- `AuthServiceTest`: Tests business logic
- `JwtTokenProviderTest`: Tests JWT token generation and validation

## API Documentation

### Swagger UI
Once the application is running, access the interactive API documentation at:
```
http://localhost:8081/swagger-ui.html
```

### OpenAPI JSON
```
http://localhost:8081/v3/api-docs
```

## Error Handling

The service returns standardized error responses:

```json
{
  "status": 401,
  "error": "Unauthorized",
  "message": "Invalid username or password",
  "timestamp": "2024-03-19T10:30:00",
  "path": "/api/auth/login",
  "validationErrors": {
    "username": "Username is required"
  }
}
```

## Common HTTP Status Codes

- `200 OK`: Successful request
- `201 CREATED`: Resource created successfully
- `400 BAD REQUEST`: Invalid input
- `401 UNAUTHORIZED`: Authentication failed
- `403 FORBIDDEN`: Access denied
- `404 NOT FOUND`: Resource not found
- `409 CONFLICT`: User already exists
- `500 INTERNAL SERVER ERROR`: Server error

## Production Deployment

### Environment Variables

```bash
export DB_HOST=your-postgres-host
export DB_PORT=5432
export DB_NAME=auth_db_prod
export DB_USER=postgres
export DB_PASSWORD=secure_password
export JWT_SECRET=your-secret-key
export SERVER_PORT=8081
```

### Build Docker Image
```bash
docker build -t auth-service:latest .
```

### Run in Production
```bash
docker run -d \
  -e SPRING_PROFILES_ACTIVE=prod \
  -e DB_HOST=postgres-host \
  -e DB_USER=postgres \
  -e DB_PASSWORD=password \
  -e JWT_SECRET=your-secret \
  -p 8081:8081 \
  auth-service:latest
```

## Troubleshooting

### Database Connection Issues
- Check PostgreSQL is running
- Verify database credentials in configuration
- Ensure database exists and is accessible

### JWT Token Errors
- Validate token format (Bearer <token>)
- Check token expiration time
- Verify JWT secret matches between services

### Authentication Failures
- Ensure user exists in database
- Verify password is correct
- Check user account status (enabled, not locked)

## Performance Tuning

### Connection Pooling
```yaml
hikari:
  maximum-pool-size: 20
  minimum-idle: 5
```

### Batch Operations
```yaml
hibernate:
  jdbc:
    batch_size: 25
```

## Contributing

1. Create a feature branch
2. Commit your changes
3. Push to the branch
4. Create a Pull Request

## Support

For issues and support, contact: support@erp.com

## License

Apache License 2.0 - See LICENSE file for details

