# Banking Management System — Backend

A Spring Boot REST API for a simulated banking application. I built this backend to handle customer accounts, authentication, money transfers, transaction records, and admin operations through a role-based API.

The React frontend is maintained separately and communicates with this service over HTTP using JSON and JWT access tokens.

## What the backend does

### Customer features

- Register with an email address and create an initial Savings or Current account.
- Sign in and receive a JWT access token.
- View a dashboard with account details, total active balance, and recent transactions.
- Create additional bank accounts and view only accounts owned by the signed-in customer.
- Transfer funds to another account.
- Browse transaction history with pagination, transaction-type filtering, and date filtering.
- View individual transactions and update profile details or password.

### Admin features

- Admin login with the ADMIN role.
- Search customers by name, email, or account number.
- View customers, accounts, and transactions with pagination.
- Enable or disable customer access.
- Activate or block bank accounts.
- Record simulated deposits and withdrawals against customer accounts.

Public registration always assigns the CUSTOMER role. The first admin account is created separately using the configured admin email and password.

## Technology Stack

**Language:** Java 27

**Backend:** Spring Boot 4.2.0, Spring MVC

**Security:** Spring Security 7.2, JWT (JJWT 0.13.0), BCrypt

**Persistence:** Spring Data JPA, Hibernate

**Database:** MySQL 8

**Validation:** Jakarta Bean Validation

**Build Tool:** Maven

## Backend Architecture

```text
com.example.bankingmanagement
│
├── config/
├── controller/
├── dto/
│   ├── request/
│   └── response/
├── entity/
│   └── enums/
├── exception/
├── mapper/
├── repository/
├── security/
└── service/
```

I separated the application into layers to keep HTTP handling, business logic, database operations, and security responsibilities independent.

## Main Database Entities

**User**
- Customer and administrator information
- Email and encrypted password
- Role and account status

**BankAccount**
- Unique account number
- Savings and Current account types
- Account balance and status
- Relationship with the account owner

**BankTransaction**
- Transaction reference number
- Amount, type and status
- Sender and receiver account references
- Transaction description and timestamp

One user can own multiple bank accounts. Transactions are associated with the relevant sender and receiver accounts.

All monetary calculations use `BigDecimal`, with database precision of `DECIMAL(19,2)`.

## Key Implementations

### Authentication and Authorization

- Password encryption using BCryptPasswordEncoder.
- JWT-based stateless authentication.
- AuthenticationManager with DaoAuthenticationProvider.
- CustomUserDetailsService for loading users from MySQL.
- JWT filter for validating incoming Bearer tokens.
- Role-based authorization for CUSTOMER and ADMIN.
- Protected REST endpoints.

### Money Transfer

The transfer operation is implemented in `TransferService` using `@Transactional`.

The service:
1. Validates the transfer amount.
2. Checks sender account ownership.
3. Verifies that both accounts exist and are active.
4. Checks the sender's available balance.
5. Locks both account records using pessimistic write locking.
6. Updates sender and receiver balances.
7. Saves the transaction with a unique reference number.

Account rows are locked in ascending database-ID order to reduce deadlock risk. The debit, credit, and transaction record are committed together.

### Account Management

- Automatic account number generation.
- Savings and Current accounts.
- Account activation and blocking.
- Customer-specific account access.
- Balance management using BigDecimal.

### Transaction Management

- Deposits, withdrawals and transfers.
- Unique transaction references.
- Paginated transaction history.
- Filtering by transaction type and date.
- Customer-specific transaction access.

### Exception Handling

Implemented centralized exception handling using `@RestControllerAdvice` and `@ExceptionHandler`.

Custom exceptions handle:
- Resource not found.
- Insufficient balance.
- Blocked accounts.
- Unauthorized operations.
- Duplicate resources.

Request validation and structured API error responses are also implemented.

## API Endpoints

All endpoints use `/api` as the base path.

### Authentication

| Method | Endpoint | Access |
|---|---|---|
| POST | `/auth/register` | Public |
| POST | `/auth/login` | Public |

### Customer APIs

| Method | Endpoint | Access |
|---|---|---|
| GET | `/customer/dashboard` | CUSTOMER |
| GET | `/accounts/my` | CUSTOMER |
| POST | `/accounts` | CUSTOMER |
| GET | `/accounts/{accountNumber}` | Account owner |
| POST | `/transfers` | CUSTOMER |
| GET | `/transactions/my` | CUSTOMER |
| GET | `/transactions/{referenceNumber}` | Transaction owner |
| GET | `/profile` | Authenticated user |
| PUT | `/profile` | Authenticated user |
| PUT | `/profile/password` | Authenticated user |

### Admin APIs

| Method | Endpoint | Access |
|---|---|---|
| GET | `/admin/customers` | ADMIN |
| PATCH | `/admin/customers/{customerId}/status` | ADMIN |
| GET | `/admin/accounts` | ADMIN |
| PATCH | `/admin/accounts/{accountNumber}/status` | ADMIN |
| POST | `/admin/accounts/{accountNumber}/deposit` | ADMIN |
| POST | `/admin/accounts/{accountNumber}/withdraw` | ADMIN |
| GET | `/admin/transactions` | ADMIN |

## Getting Started

### Prerequisites

- JDK 27
- Maven
- MySQL 8
- IntelliJ IDEA

### Database Setup

Create the database in MySQL Workbench:

```sql
CREATE DATABASE banking_db
CHARACTER SET utf8mb4
COLLATE utf8mb4_unicode_ci;
```

### Environment Variables

Configure these three variables in IntelliJ IDEA under:

Run → Edit Configurations → Environment Variables

```text
DB_PASSWORD=YOUR_MYSQL_PASSWORD
JWT_SECRET=YOUR_BASE64_JWT_SECRET
ADMIN_PASSWORD=YOUR_ADMIN_PASSWORD
```

The JWT secret must be Base64-encoded and contain at least 32 random bytes. Keep the same secret between application restarts.

The initial admin email is `admin@bank.com`. Its password is supplied using `ADMIN_PASSWORD` and must be at least 12 characters.

The initial administrator is created only if no ADMIN account already exists.

### Run the Backend

Open the project in IntelliJ IDEA and run:

```bash
mvn spring-boot:run
```

Backend API:

`http://localhost:8080/api`

## Configuration Notes

- MySQL connection settings are maintained in `application.properties`.
- Hibernate schema updates are enabled for local development.
- CORS is configured for the local React frontend.
- JWT access-token expiration is configured to 15 minutes.
- Sensitive configuration values are kept outside the Java source files.

## Project Scope

This is a simulated banking project built for learning and portfolio use. It does not connect to real bank accounts, payment gateways, or banking networks and must not be used to process real funds or store real customer data.