# Library Management System

A console-based Java application to manage library operations, backed by **JDBC** and **MySQL**.

---

## Features

| Area | What it does |
|------|--------------|
| **Books** | Add, view all, search (title/author), update, delete (guarded — blocked if copies are out) |
| **Members** | Add (with email & phone validation), view all, search, delete (guarded — blocked if books unreturned) |
| **Issues** | Issue book (availability + duplicate-issue check), return book, view active issues |
| **Reports** | Member issue history (all time), overdue report with accrued fine |
| **Fine** | Rs. 2 / day after 14-day loan period; calculated automatically on return |
| **Safety** | Transactional issue/return, `available` count kept consistent, custom `LibraryException` for rule violations |

---

## Tech Stack

- **Java 11+** — OOP (model + DAO pattern), Collections, try-with-resources
- **JDBC** — `PreparedStatement`, transactions, `FOR UPDATE` row locks
- **MySQL 5.7 / 8.x** — InnoDB, foreign keys, indexes, `utf8mb4`

---

## Project Structure

```
library-management-system/
├── database.sql                  ← run this first to create the schema
├── lib/                          ← place mysql-connector-j-*.jar here
├── README.md
└── src/com/library/
    ├── Main.java                 ← console menu (14 options)
    ├── Book.java                 ← Book model
    ├── Member.java               ← Member model
    ├── BookDAO.java              ← CRUD + search for books
    ├── MemberDAO.java            ← CRUD + search + validation for members
    ├── IssueDAO.java             ← issue/return/history/overdue
    ├── DBConnection.java         ← single connection factory (env-var aware)
    ├── LibraryException.java     ← custom checked exception
    └── TestConnection.java       ← quick DB connectivity test
```

---

## Setup

### 1. Prerequisites
- JDK 11 or later
- MySQL 5.7 or later
- [MySQL Connector/J](https://dev.mysql.com/downloads/connector/j/) JAR

### 2. Create the database

```bash
mysql -u root -p < database.sql
```

### 3. Add the JDBC driver

Download `mysql-connector-j-*.jar` and place it inside the `lib/` folder.

### 4. Configure credentials *(optional)*

By default the app connects with:

| Setting | Default |
|---------|---------|
| URL | `jdbc:mysql://localhost:3306/library_db` |
| User | `root` |
| Password | *(empty)* |

Override at runtime using environment variables — no code change needed:

```bash
# Linux / macOS
export DB_URL="jdbc:mysql://localhost:3306/library_db?useSSL=false&serverTimezone=UTC"
export DB_USER="root"
export DB_PASS="your_password"

# Windows PowerShell
$env:DB_URL  = "jdbc:mysql://localhost:3306/library_db?useSSL=false&serverTimezone=UTC"
$env:DB_USER = "root"
$env:DB_PASS = "your_password"
```

---

## Compile & Run

### Linux / macOS

```bash
# Compile
javac -cp "lib/*" -d out src/com/library/*.java

# Run
java -cp "out:lib/*" com.library.Main

# Test DB connection only
java -cp "out:lib/*" com.library.TestConnection
```

### Windows (PowerShell)

```powershell
# Compile
javac -cp "lib/*" -d out src/com/library/*.java

# Run  (semicolon as classpath separator on Windows)
java -cp "out;lib/*" com.library.Main

# Test DB connection only
java -cp "out;lib/*" com.library.TestConnection
```

### Eclipse / IntelliJ

1. Create a new Java project and point the source folder at `src/`.
2. Add `lib/mysql-connector-j-*.jar` under **Build Path → Add External JARs**.
3. Run `Main` as a Java Application.

---

## Menu Overview

```
┌─── BOOKS ──────────────────────────────────┐
│  1. Add Book        2. View All Books       │
│  3. Search Books    4. Update Book          │
│  5. Delete Book                             │
├─── MEMBERS ────────────────────────────────┤
│  6. Add Member      7. View All Members     │
│  8. Search Members  9. Delete Member        │
├─── ISSUES ─────────────────────────────────┤
│ 10. Issue Book     11. Return Book          │
│ 12. Active Issues  13. Member History       │
│ 14. Overdue Report                          │
├────────────────────────────────────────────┤
│  0. Exit                                    │
└────────────────────────────────────────────┘
```

---

## Business Rules

- A member **cannot** issue the same book twice without returning it first.
- A book **cannot** be deleted while copies are unreturned.
- A member **cannot** be deleted while they hold unreturned books.
- Reducing a book's quantity **below** the number of currently-issued copies is rejected.
- Fine is **Rs. 2 per day** for every day past the 14-day due date.
