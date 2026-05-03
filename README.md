# Internal Trust Bank System

Full-stack banking application with a Spring Boot backend and a React/Vite frontend for `ADMIN`, `MANAGER`, `STAFF`, and `USER` roles.

## Projects

- `banking-system-backend`
  - Java 21
  - Spring Boot 3
  - PostgreSQL
  - JWT auth with role + branch claims
  - Optimistic locking for financial operations
- `banking-system-frontend`
  - React 18
  - Vite
  - Axios
  - Role-based dashboards and responsive UI

## Bank Configuration

The bank identity is configured from backend properties:

```properties
bank.name=INTERNAL TRUST BANK
bank.email=internaltrustbank@inttbnk.com
bank.phone-number=14142434910
```

The frontend reads these values through the public backend API and uses them in the navbar, About page, and Contact page.

## Backend Setup

Create PostgreSQL database:

```sql
CREATE DATABASE banking_system;
```

Run the backend:

```powershell
cd banking-system-backend
.\gradlew.bat bootRun
```

Environment overrides:

```powershell
$env:DB_URL="jdbc:postgresql://localhost:5432/banking_system"
$env:DB_USERNAME="postgres"
$env:DB_PASSWORD="your-password"
$env:CORS_ALLOWED_ORIGIN="http://localhost:5173"
```

## Frontend Setup

```powershell
cd banking-system-frontend
npm install
npm run dev
```

Optional frontend API override:

```powershell
$env:VITE_API_BASE_URL="http://localhost:8080/api"
```

## Startup Seeding

- Role definitions (`ADMIN`, `MANAGER`, `STAFF`, `USER`) are created automatically if missing.
- Branches and users are not auto-created anymore.
- Add branch and user data manually through SQL, admin APIs, or your preferred setup flow.

## Key Features

- Role-based dashboards for `ADMIN`, `MANAGER`, `STAFF`, and `USER`
- Responsive dashboard layout with:
  - fixed navbar
  - collapsible sidebar
  - notification dropdown
  - profile menu
  - dark mode
- Public About and Contact pages backed by bank configuration
- Branch management for admins
- Manager staff management with activity drill-down
- Branch-scoped staff, accounts, and transaction visibility for manager/staff roles
- User transaction history with filters and pagination
- Transfer flow with PIN modal and confirmation state
- OTP verification screen with resend support and timer
- Statement generation/download UI with date-range filtering
- Debit card request/block UI and branch-scoped staff approval queue
- Complaint and enquiry ticket workflow

## Backend Notes

- JWT includes:
  - `role`
  - `branch_id`
- Financial APIs remain synchronous and transactional:
  - deposit
  - withdraw
  - transfer
- Async/non-blocking behavior is used for secondary flows such as email and async audit logging
- `Account.version` uses optimistic locking
- Transfer creates debit + credit transaction rows in a single transaction
- Email logging happens before send attempts, and mail failures do not block core operations

## Mail / OTP Properties

```properties
mail_enable=0
otp.expire-minutes=5
otp.max-attempts=3
spring.mail.host=smtp.gmail.com
spring.mail.port=587
spring.mail.username=
spring.mail.password=
```

When `mail_enable=0`, OTP defaults to `111111`.

## Logging

- Important API requests and error events are written to `banking-system-backend/logs/banking-system.log`.
- The log file uses Spring Boot rolling policies with size and history limits.
- Startup no longer inserts default branches or users automatically.

## Build Verification

Backend compile:

```powershell
cd banking-system-backend
.\gradlew.bat compileJava
```

Frontend production build:

```powershell
cd banking-system-frontend
npm run build
```
