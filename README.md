# CircleUp Backend

This repository establishes the backend workspace for CircleUp. **Only Auth Service is implemented.**
The other service directories are architectural placeholders, not working services.

## Stack
- Java 21
- Spring Boot 3.5.7
- Maven
- PostgreSQL
- Spring Data JPA + Flyway
- Spring Security
- JWT access tokens + opaque refresh tokens
- OpenAPI 3.1 contract + Swagger UI
- Docker Compose for local PostgreSQL

## Folder structure
```text
circleup-backend/
├── api-contracts/
│   └── auth-service.yaml
├── architecture/
│   ├── service-boundaries.md
│   ├── api-standards.md
│   └── security-standards.md
├── services/
│   ├── auth-service/             # Implemented Spring Boot application
│   ├── user-service/             # Placeholder only
│   ├── group-service/            # Placeholder only
│   ├── location-service/         # Placeholder only
│   ├── media-service/            # Placeholder only
│   ├── expense-service/          # Placeholder only
│   ├── event-service/            # Placeholder only
│   ├── notification-service/     # Placeholder only
│   └── admin-service/            # Placeholder only
├── infrastructure/
│   └── docker-compose.yml
└── shared-contracts/
    └── grpc-protos/              # Reserved for future .proto contracts
```

## Prerequisites
- JDK 21
- Docker Desktop
- PowerShell (commands below assume Windows)

## 1. Configure environment
From the repository root:

```powershell
Copy-Item services/auth-service/.env.example services/auth-service/.env
```

Edit `.env` and replace `JWT_SECRET_BASE64` with a secure Base64-encoded secret.
Generate one with:

```powershell
$bytes = New-Object byte[] 32
[System.Security.Cryptography.RandomNumberGenerator]::Fill($bytes)
[Convert]::ToBase64String($bytes)
```

Do not commit `.env`.

## 2. Start PostgreSQL
```powershell
docker compose -f infrastructure/docker-compose.yml up -d
```

## 3. Run Auth Service
```powershell
cd services/auth-service
$env:DB_URL = "jdbc:postgresql://localhost:5432/circleup_auth"
$env:DB_USERNAME = "circleup"
$env:DB_PASSWORD = "circleup_local_password"
$env:JWT_SECRET_BASE64 = "<your-generated-base64-secret>"
.\mvnw.cmd spring-boot:run
```

If Maven Wrapper files are not present, use installed Maven:
```powershell
mvn spring-boot:run
```

Swagger UI:
`http://localhost:8081/swagger-ui/index.html`

OpenAPI JSON:
`http://localhost:8081/v3/api-docs`

Health:
`http://localhost:8081/actuator/health`

## 4. Test the flow
Register:
```http
POST http://localhost:8081/api/v1/auth/register
Content-Type: application/json

{
  "email": "ram@example.com",
  "password": "StrongPass123!",
  "displayName": "Ram Prabhu"
}
```

Login:
```http
POST http://localhost:8081/api/v1/auth/login
Content-Type: application/json

{
  "email": "ram@example.com",
  "password": "StrongPass123!"
}
```

Use the returned `accessToken` as:
`Authorization: Bearer <accessToken>`

Refresh:
```http
POST http://localhost:8081/api/v1/auth/refresh
Content-Type: application/json

{ "refreshToken": "<refreshToken>" }
```

Logout:
```http
POST http://localhost:8081/api/v1/auth/logout
Content-Type: application/json

{ "refreshToken": "<refreshToken>" }
```

Current authenticated identity:
```http
GET http://localhost:8081/api/v1/auth/me
Authorization: Bearer <accessToken>
```

## Important design boundaries
- Auth Service owns credentials, password hashes, refresh-token records and authentication.
- User Service (not implemented) will own profile data and user-facing profile operations.
- Auth Service does not directly read or write another service's database.
- The registration endpoint currently accepts `displayName` only as a registration-time identity attribute. A later User Service integration can own the full profile.
- Registration age policy is not hardcoded here. Before production registration is enabled, integrate a centrally managed policy service/configuration approved by the product owner. Do not silently invent age limits.
- This is a development foundation, not a production security sign-off. Review rate limiting, email verification, password reset, secret management, key rotation, audit logging, abuse protection and deployment TLS before production.

## Build
```powershell
cd services/auth-service
.\mvnw.cmd clean test
.\mvnw.cmd package
```
