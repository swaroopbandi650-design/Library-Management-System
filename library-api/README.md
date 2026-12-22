# Library Management System — Spring Boot REST API

Spring Boot 3.2 · Java 17 · MySQL · JWT · Maven

---

## Project Structure

```
library-api/
├── pom.xml
└── src/
    ├── main/
    │   ├── java/com/library/api/
    │   │   ├── LibraryApiApplication.java
    │   │   ├── config/          SecurityConfig.java, AdminSeeder.java
    │   │   ├── controller/      AuthController, BookController, MemberController,
    │   │   │                    IssueController, StatsController
    │   │   ├── dto/             *Request / *Response POJOs
    │   │   ├── entity/          Book, Member, Issue, User
    │   │   ├── exception/       LibraryException, GlobalExceptionHandler
    │   │   ├── repository/      *Repository interfaces (Spring Data JPA)
    │   │   ├── security/        JwtUtils, JwtAuthFilter, LibraryUserDetailsService
    │   │   └── service/         BookService, MemberService, IssueService,
    │   │                        AuthService, StatsService
    │   └── resources/
    │       ├── application.yml
    │       └── schema.sql       ← migration script
    └── test/
        └── java/com/library/api/service/
            └── IssueServiceTest.java
```

---

## Setup

### 1. Prerequisites
- JDK 17+
- Maven 3.8+
- MySQL 8.0+

### 2. Create / migrate the database

```powershell
# Run the migration script against the existing library_db
Get-Content src/main/resources/schema.sql |
  & "C:\Program Files\MySQL\MySQL Server 8.0\bin\mysql.exe" -u root -pSwaroop@123 library_db
```

### 3. Environment variables (optional — defaults work out of the box)

| Variable      | Default                                              | Purpose              |
|---------------|------------------------------------------------------|----------------------|
| `DB_URL`      | `jdbc:mysql://localhost:3306/library_db?...`         | JDBC connection URL  |
| `DB_USER`     | `root`                                               | DB username          |
| `DB_PASS`     | `Swaroop@123`                                        | DB password          |
| `JWT_SECRET`  | base64 string in application.yml                     | HMAC-SHA key         |
| `CORS_ORIGIN` | `http://localhost:5173`                              | React dev server     |
| `ADMIN_USER`  | `admin`                                              | Seed admin username  |
| `ADMIN_PASS`  | `Admin@123`                                          | Seed admin password  |

Set in PowerShell:
```powershell
$env:DB_PASS     = "Swaroop@123"
$env:JWT_SECRET  = "your-very-long-secret-key-here"
$env:ADMIN_PASS  = "Admin@123"
```

### 4. Build and run

```powershell
cd library-api
mvn spring-boot:run
```

The API starts on **http://localhost:8080**

### 5. Run tests

```powershell
mvn test
```

---

## API Reference

### Authentication

| Method | Endpoint           | Auth | Body                              | Response                     |
|--------|--------------------|------|-----------------------------------|------------------------------|
| POST   | `/api/auth/login`  | None | `{username, password}`            | `{token, username, role}`    |

All other endpoints require `Authorization: Bearer <token>` header.

---

### Books

| Method | Endpoint          | Description                         |
|--------|-------------------|-------------------------------------|
| GET    | `/api/books`      | List all books                      |
| GET    | `/api/books?search=kw` | Search by title or author      |
| GET    | `/api/books/{id}` | Get book by ID                      |
| POST   | `/api/books`      | Add a new book                      |
| PUT    | `/api/books/{id}` | Update book                         |
| DELETE | `/api/books/{id}` | Delete book (fails if issues active)|

**Book request body:**
```json
{ "title": "Clean Code", "author": "Robert Martin", "quantity": 5 }
```

---

### Members

| Method | Endpoint                  | Description                              |
|--------|---------------------------|------------------------------------------|
| GET    | `/api/members`            | List all members                         |
| GET    | `/api/members?search=kw`  | Search by name, email, or phone          |
| GET    | `/api/members/{id}`       | Get member by ID                         |
| POST   | `/api/members`            | Add a new member                         |
| PUT    | `/api/members/{id}`       | Update member                            |
| DELETE | `/api/members/{id}`       | Delete member (fails if books unreturned)|
| GET    | `/api/members/{id}/issues`| Full issue history for a member          |

**Member request body:**
```json
{ "name": "Swaroop", "email": "swaroop@gmail.com", "phone": "9876543210" }
```

---

### Issues

| Method | Endpoint                  | Description                        |
|--------|---------------------------|------------------------------------|
| POST   | `/api/issues`             | Issue a book to a member           |
| POST   | `/api/issues/{id}/return` | Return a book (calculates fine)    |
| GET    | `/api/issues/active`      | All unreturned issues              |
| GET    | `/api/issues/overdue`     | All overdue issues                 |

**Issue request body:**
```json
{ "bookId": 1, "memberId": 1 }
```

**Return response:**
```json
{
  "issueId": 3,
  "returnDate": "2026-09-30",
  "fine": 10.00,
  "message": "Book returned late. Fine: Rs. 10.00"
}
```

---

### Stats

| Method | Endpoint     | Description            |
|--------|--------------|------------------------|
| GET    | `/api/stats` | Dashboard counters     |

**Stats response:**
```json
{
  "totalBooks": 20,
  "totalMembers": 15,
  "activeIssues": 8,
  "overdueIssues": 2,
  "availableBooks": 47
}
```

---

## Business Rules

| Rule | Behaviour |
|------|-----------|
| Loan period | 14 days |
| Fine | Rs. 2.00 per day past due date (BigDecimal) |
| Issue — no copies | 409 Conflict |
| Issue — book not found | 404 Not Found |
| Issue — member not found | 404 Not Found |
| Issue — duplicate active | 409 Conflict |
| Return — already returned | 409 Conflict |
| Delete book — active issues | 409 Conflict |
| Delete member — unreturned books | 409 Conflict |
| Update book — qty < issued copies | 400 Bad Request |
| Duplicate member email | 409 "Email already registered" |

---

## Postman Sample Requests

### 1. Login
```
POST http://localhost:8080/api/auth/login
Content-Type: application/json

{
  "username": "admin",
  "password": "Admin@123"
}
```

### 2. Add a Book
```
POST http://localhost:8080/api/books
Authorization: Bearer <token>
Content-Type: application/json

{
  "title": "The Alchemist",
  "author": "Paulo Coelho",
  "quantity": 5
}
```

### 3. Add a Member
```
POST http://localhost:8080/api/members
Authorization: Bearer <token>
Content-Type: application/json

{
  "name": "Swaroop",
  "email": "swaroop@gmail.com",
  "phone": "9876543210"
}
```

### 4. Issue a Book
```
POST http://localhost:8080/api/issues
Authorization: Bearer <token>
Content-Type: application/json

{
  "bookId": 1,
  "memberId": 1
}
```

### 5. Return a Book
```
POST http://localhost:8080/api/issues/1/return
Authorization: Bearer <token>
```

### 6. Search Books
```
GET http://localhost:8080/api/books?search=alchemist
Authorization: Bearer <token>
```

### 7. View Overdue Issues
```
GET http://localhost:8080/api/issues/overdue
Authorization: Bearer <token>
```

### 8. Dashboard Stats
```
GET http://localhost:8080/api/stats
Authorization: Bearer <token>
```

---

## Error Response Format

All errors return:
```json
{ "message": "Human-readable description" }
```

| Status | When |
|--------|------|
| 400    | Validation failure or bad business input |
| 401    | Missing / invalid JWT or wrong credentials |
| 404    | Resource not found |
| 409    | Business rule conflict |
| 500    | Unexpected server error |
