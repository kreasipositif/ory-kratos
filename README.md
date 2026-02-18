# Ory Kratos Registration Application

Spring Boot application demonstrating user registration and email verification with Ory Kratos.

## 🚀 Quick Start

### Prerequisites
- Docker & Docker Compose
- JDK 21 (for local development)
- Maven (for local development)

### Running with Docker Compose

1. **Start all services:**
   ```bash
   docker-compose up -d
   ```

2. **Check service status:**
   ```bash
   docker-compose ps
   ```

3. **View logs:**
   ```bash
   docker-compose logs -f registration-app
   ```

## 📋 Services

| Service | Port | Description |
|---------|------|-------------|
| registration-app | 8080 | Spring Boot Application |
| kratos (Public API) | 4433 | Ory Kratos Public API |
| kratos (Admin API) | 4434 | Ory Kratos Admin API |
| MailSlurper | 4436 | Email Testing Interface |
| PostgreSQL | 5432 | Database |

## 🔐 API Endpoints

### Registration Flow

#### 1. Initialize Registration
```bash
GET http://localhost:8080/api/v1/registration/init
```

#### 2. Register User
```bash
POST http://localhost:8080/api/v1/registration/register
Content-Type: application/json

{
  "email": "user@example.com",
  "password": "SecurePassword123!",
  "firstName": "John",
  "lastName": "Doe"
}
```

#### 3. Get Identity
```bash
GET http://localhost:8080/api/v1/registration/identity/{identityId}
```

#### 4. Verify Session
```bash
GET http://localhost:8080/api/v1/registration/session
Headers:
  X-Session-Token: {session-token}
```

### Email Verification Flow

#### 1. Request Verification Code
```bash
POST http://localhost:8080/api/v1/registration/verification/request
Content-Type: application/json

{
  "email": "user@example.com"
}
```

**Response:** Kratos sends a verification code to the email (check MailSlurper at http://localhost:4436)

#### 2. Submit Verification Code
```bash
POST http://localhost:8080/api/v1/registration/verification/verify
Content-Type: application/json

{
  "email": "user@example.com",
  "code": "123456"
}
```

**Response:** Returns verification status with state `passed_challenge` on success
