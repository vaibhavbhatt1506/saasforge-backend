# SaasForge Backend

A Spring Boot SaaS boilerplate with JWT authentication, PostgreSQL, and Stripe billing.

## Tech Stack

- **Java 25** + **Spring Boot 3.5**
- **PostgreSQL 15** — database
- **Spring Security** — authentication & authorization
- **JWT (jjwt 0.12.3)** — stateless token auth
- **Stripe Java SDK 24.3** — subscription billing
- **Hibernate / Spring Data JPA** — ORM
- **Lombok** — boilerplate reduction
- **Maven** — build tool

## Prerequisites

- Java 25
- Maven 3.9+
- PostgreSQL 15 running on `localhost:5432`

## Setup

**1. Create the database**
```bash
psql -U postgres -c "CREATE DATABASE saasforge;"
```

**2. Configure credentials**

Edit `src/main/resources/application.yaml`:
```yaml
spring:
  datasource:
    url: jdbc:postgresql://localhost:5432/saasforge
    username: YOUR_DB_USERNAME
    password: YOUR_DB_PASSWORD

stripe:
  secret-key: sk_test_YOUR_STRIPE_SECRET_KEY
```

**3. Run the app**
```bash
mvn spring-boot:run
```

App starts on `http://localhost:8080`

## Project Structure

```
src/main/java/com/vaibhav/saasforge/
├── SaasforgeApplication.java
├── CorsConfig.java
├── auth/
│   ├── AuthController.java
│   ├── AuthRequest.java
│   ├── AuthResponse.java
│   ├── AuthService.java
│   ├── JwtAuthFilter.java
│   ├── JwtService.java
│   └── SecurityConfig.java
├── user/
│   ├── User.java
│   ├── Role.java
│   └── UserRepository.java
└── subscription/
    ├── Subscription.java
    ├── SubscriptionStatus.java
    ├── SubscriptionRepository.java
    ├── SubscriptionService.java
    └── SubscriptionController.java
```

## API Endpoints

### Auth
| Method | Endpoint | Auth | Description |
|--------|----------|------|-------------|
| POST | `/api/auth/register` | Public | Register new user |
| POST | `/api/auth/login` | Public | Login, returns JWT |
| GET | `/api/auth/me` | Bearer token | Get current user |

### Subscription
| Method | Endpoint | Auth | Description |
|--------|----------|------|-------------|
| POST | `/api/subscription/checkout` | Bearer token | Create Stripe checkout session |
| GET | `/api/subscription/status` | Bearer token | Get subscription status |

## Authentication Flow

1. Register or login → receive JWT token
2. Include token in all protected requests:
```
Authorization: Bearer <token>
```
3. Token expires after 24 hours

## Register Example

```bash
curl -X POST http://localhost:8080/api/auth/register \
  -H "Content-Type: application/json" \
  -d '{"name":"John Doe","email":"john@example.com","password":"secret123"}'
```

Response:
```json
{ "token": "eyJhbGci..." }
```

## Checkout Example

```bash
curl -X POST http://localhost:8080/api/subscription/checkout \
  -H "Authorization: Bearer <token>" \
  -H "Content-Type: application/json" \
  -d '{"priceId":"price_xxx"}'
```

Response:
```json
{ "url": "https://checkout.stripe.com/..." }
```

## Database Tables

| Table | Description |
|-------|-------------|
| `users` | id, name, email, password (hashed), role, created_at |
| `subscriptions` | id, user_id, stripe_customer_id, stripe_subscription_id, status, plan_name, current_period_end |

## Security

- Passwords hashed with **BCrypt**
- JWT signed with **HMAC-SHA256**
- Stateless sessions — no server-side session storage
- CORS configured for `http://localhost:5173`
- All routes protected except `/api/auth/**`
- ## Related
- Frontend: https://github.com/vaibhavbhatt1506/saasforge-frontend
