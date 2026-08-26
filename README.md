# 📚 Enterprise Library Management System (Lumina Libs)

An enterprise-grade, full-stack **Library Management System** built with **Java 21**, **Spring Boot 3**, **Hibernate / Spring Data JPA**, **H2 Database**, **Thymeleaf**, and modern **Glassmorphic CSS**.

This project provides an end-to-end solution for managing library catalogs, multi-branch shelving, member directories, book circulation, overdue fine calculations, payment processing, reservation queues, ratings & reviews, audit logs, data exports (CSV), and RESTful APIs.

---

## 🌟 Key Features & Enterprise Modules

### 1. 📖 Book Catalog & Multi-Branch Shelving
- Catalog books with ISBN, Author, Category, Publisher, Publication Year, Total Copies, and Available Copies.
- **Multi-Branch Support**: Track items across branches (e.g. *Central Library*, *Science & Tech Branch*).
- **Shelf Location Tags**: Precise physical positioning (e.g., `Floor 2 - Shelf 4B`).
- **Live Search & Category Filter**: Instant keyword search across title, author, and ISBN with category filtering.

### 2. 👥 Member Directory Management
- Register members with membership classification (`STUDENT`, `FACULTY`, `REGULAR`).
- Track member status (`ACTIVE`, `SUSPENDED`, `INACTIVE`), email, phone, and registration timestamp.

### 3. 🔄 Circulation & Loan Tracking
- **Check-Out (Issue Book)**: Automatic decrement of available book copies and due date calculation (default 14 days).
- **Check-In (Process Return)**: Automatic increment of available copies and instant computation of late return fines ($1.00/day overdue).
- **Overdue Monitoring**: Highlights overdue items with dynamic status tags.

### 4. 📌 Book Reservation Queue System
- Members can place a **Reservation Hold** when all copies of a book are out of stock.
- **Queue Priority**: Automated queue position tracking.
- **Auto-Allocation on Return**: When a book is returned, if holds exist, the system automatically marks it `READY_FOR_PICKUP` for the next member in queue.

### 5. 💳 Fine Payments & Revenue Tracking
- Record fine payments for overdue books with payment methods (`CASH`, `CREDIT/DEBIT CARD`, `ONLINE PORTAL`, `WAIVED`).
- Generates unique transaction references (e.g. `TXN-894721`).
- Tracks total library fine revenue collected.

### 6. ⭐ Ratings & Reviews Engine
- Members can rate books on a scale of 1 to 5 stars and write textual reviews.
- Dynamic computation of average ratings per book displayed in catalog.

### 7. 📋 Real-Time Security & Audit Activity Trail
- Automatic logging of critical system events (Book Addition, Loan Issue, Book Return, Fine Payment, Reservation Hold, System Setup).
- Dedicated Admin Audit Stream viewable under `/audit-logs`.

### 8. 📥 Data Reporting & CSV Exports
- One-click export for:
  - **Books Catalog Report** (`/reports/books/csv`)
  - **Members Directory Report** (`/reports/members/csv`)
  - **Loans & Borrowing History Report** (`/reports/loans/csv`)

### 9. 🔌 RESTful JSON API
- Full programmatic JSON endpoints under `/api/v1/...` for third-party mobile apps or external integrations.

---

## 🏗️ System Architecture

```
                                  ┌──────────────────────────────────────────┐
                                  │            Browser Client                │
                                  └────────────────────┬─────────────────────┘
                                                       │
                                  ┌────────────────────▼─────────────────────┐
                                  │           Spring MVC / REST              │
                                  │    Controllers & Thymeleaf Template      │
                                  └────────────────────┬─────────────────────┘
                                                       │
         ┌─────────────────────────────────────────────┼─────────────────────────────────────────────┐
         │                                             │                                             │
┌────────▼────────┐                          ┌─────────▼────────┐                           ┌────────▼────────┐
│  Book Service   │                          │  Borrow Service  │                           │ Audit & Report  │
│  & Category     │                          │  & Reservations  │                           │     Service     │
└────────┬────────┘                          └─────────┬────────┘                           └────────┬────────┘
         │                                             │                                             │
         └─────────────────────────────────────────────┼─────────────────────────────────────────────┘
                                                       │
                                  ┌────────────────────▼─────────────────────┐
                                  │         Spring Data JPA / Hibernate      │
                                  └────────────────────┬─────────────────────┘
                                                       │
                                  ┌────────────────────▼─────────────────────┐
                                  │        H2 Database (In-Memory / File)    │
                                  └──────────────────────────────────────────┘
```

---

## 🗄️ Database Schema & Entity Relationships

The application uses Hibernate 6 ORM mapping to manage 9 relational tables:

```
  +------------------+         +------------------+         +------------------+
  |    Category      |         |      Book        |         |  LibraryBranch   |
  +------------------+         +------------------+         +------------------+
  | PK id            |<--------| FK category_id   |-------->| PK id            |
  |    name          |         | FK branch_id     |         |    name          |
  |    description   |         | PK id            |         |    address       |
  +------------------+         |    title, author |         +------------------+
                               |    isbn, copies  |
                               |    shelf_location|
                               +--------+---------+
                                        |
       +--------------------------------+--------------------------------+
       |                                |                                |
       v                                v                                v
+------------------+          +------------------+             +------------------+
|   BorrowRecord   |          |   Reservation    |             |   BookReview     |
+------------------+          +------------------+             +------------------+
| PK id            |          | PK id            |             | PK id            |
| FK book_id       |          | FK book_id       |             | FK book_id       |
| FK member_id     |          | FK member_id     |             | FK member_id     |
|    issue_date    |          |    queue_position|             |    rating (1-5)  |
|    due_date      |          |    status        |             |    review_text   |
|    fine_amount   |          +------------------+             +------------------+
+--------+---------+
         |
         v
+------------------+          +------------------+             +------------------+
|   FinePayment    |          |     Member       |             |    AuditLog      |
+------------------+          +------------------+             +------------------+
| PK id            |          | PK id            |             | PK id            |
| FK borrow_rec_id |          |    full_name     |             |    action        |
| FK member_id     |          |    email, phone  |             |    description   |
|    amount_paid   |          |    status        |             |    timestamp     |
+------------------+          +------------------+             +------------------+
```

---

## 💻 Tech Stack & Dependencies

- **Java**: 21 (JDK 21 LTS)
- **Framework**: Spring Boot 3.2.5
- **ORM / JPA**: Hibernate 6.x / Spring Data JPA
- **Database**: H2 Database (zero external database configuration required)
- **Web Layer**: Spring MVC, Tomcat Embedded
- **Template Engine**: Thymeleaf
- **Frontend Styling**: CSS3 (Glassmorphic dark teal theme, Plus Jakarta Sans & Space Grotesk fonts)
- **Build Tool**: Apache Maven (Maven Wrapper `mvnw.cmd` included)

---

## 🚀 Quick Start Guide

### Prerequisites
- Java Development Kit (JDK 21 or higher) installed on your system.

### Step 1: Clone or Open Workspace
Open a terminal inside the project directory:
```bash
cd "Library Management sysytem"
```

### Step 2: Build & Compile Project
Use the included Maven Wrapper script to compile the application:
```cmd
.\mvnw.cmd clean compile
```

### Step 3: Run Application
Start the Spring Boot web application:
```cmd
.\mvnw.cmd spring-boot:run
```

### Step 4: Access Web Portal
Open your web browser and navigate to:
- **Main Web Dashboard**: [http://localhost:8080](http://localhost:8080)
- **Book Catalog**: [http://localhost:8080/books](http://localhost:8080/books)
- **Member Directory**: [http://localhost:8080/members](http://localhost:8080/members)
- **Loans & Circulation**: [http://localhost:8080/loans](http://localhost:8080/loans)
- **Reservations Queue**: [http://localhost:8080/reservations](http://localhost:8080/reservations)
- **Fine Payments**: [http://localhost:8080/fines](http://localhost:8080/fines)
- **Security Audit Logs**: [http://localhost:8080/audit-logs](http://localhost:8080/audit-logs)
- **H2 Database Console**: [http://localhost:8080/h2-console](http://localhost:8080/h2-console)
  - JDBC URL: `jdbc:h2:mem:librarydb`
  - User: `sa`
  - Password: *(leave empty)*

---

## 📡 REST API Reference

The application exposes RESTful JSON endpoints under `/api/v1/`:

### 1. Summary Statistics
- **Endpoint**: `GET /api/v1/stats`
- **Response Example**:
  ```json
  {
    "totalBooks": 6,
    "availableBooks": 5,
    "totalMembers": 4,
    "activeLoans": 3,
    "overdueLoans": 0,
    "pendingReservations": 1,
    "totalFinesCollected": 3.00
  }
  ```

### 2. Books API
- **`GET /api/v1/books`**: Retrieve list of all cataloged books.
- **`GET /api/v1/books/{id}`**: Retrieve specific book details by ID.
- **`POST /api/v1/books`**: Add a new book programmatically.
  - **Request Body Example**:
    ```json
    {
      "title": "Clean Architecture",
      "author": "Robert C. Martin",
      "isbn": "978-0134494166",
      "publisher": "Prentice Hall",
      "publicationYear": 2017,
      "totalCopies": 5,
      "availableCopies": 5,
      "shelfLocation": "Floor 2 - Shelf 1A"
    }
    ```

### 3. Members API
- **`GET /api/v1/members`**: Retrieve list of all registered members.

### 4. Loans API
- **`GET /api/v1/loans`**: Retrieve borrowing transaction records.

### 5. Reservations API
- **`GET /api/v1/reservations`**: Retrieve active book reservation holds.

### 6. Audit Activity Logs API
- **`GET /api/v1/audit-logs`**: Retrieve audit log stream.

---

## 📥 Data Export Exporters

Export dataset reports in CSV format directly:
- **Download Books CSV**: [http://localhost:8080/reports/books/csv](http://localhost:8080/reports/books/csv)
- **Download Members CSV**: [http://localhost:8080/reports/members/csv](http://localhost:8080/reports/members/csv)
- **Download Loans CSV**: [http://localhost:8080/reports/loans/csv](http://localhost:8080/reports/loans/csv)

---

## 📂 Project Directory Structure

```
Library Management sysytem/
├── pom.xml                                    # Maven dependencies & build configuration
├── mvnw.cmd                                   # Windows Maven wrapper script
├── apache-maven-3.9.6/                        # Embedded Maven distribution
├── README.md                                  # Complete project documentation
└── src/
    └── main/
        ├── java/
        │   └── com/library/management/
        │       ├── LibraryManagementApplication.java  # Application entry point
        │       ├── config/
        │       │   └── DataInitializer.java           # DB seed runner
        │       ├── controller/
        │       │   ├── ApiController.java             # REST API controller
        │       │   ├── AuditLogController.java        # Security audit log view controller
        │       │   ├── BookController.java            # Book catalog MVC controller
        │       │   ├── BorrowController.java          # Loan circulation controller
        │       │   ├── DashboardController.java       # Main overview dashboard controller
        │       │   ├── FinePaymentController.java     # Fine payment controller
        │       │   ├── MemberController.java          # Member management controller
        │       │   ├── ReportController.java          # CSV export controller
        │       │   └── ReservationController.java     # Hold queue controller
        │       ├── model/
        │       │   ├── AuditLog.java                  # Activity log entity
        │       │   ├── Book.java                      # Book entity
        │       │   ├── BookReview.java                # Review entity
        │       │   ├── BorrowRecord.java              # Loan entity
        │       │   ├── Category.java                  # Book genre entity
        │       │   ├── FinePayment.java               # Fine payment entity
        │       │   ├── LibraryBranch.java             # Branch entity
        │       │   ├── Member.java                    # Member entity
        │       │   └── Reservation.java               # Reservation hold entity
        │       ├── repository/                        # Spring Data JPA interfaces
        │       └── service/                           # Business logic services
        └── resources/
            ├── application.properties                 # Spring Boot application configuration
            ├── static/
            │   ├── css/style.css                      # Custom glassmorphism CSS
            │   └── js/app.js                          # Dynamic UI scripts
            └── templates/
                ├── audit-logs.html                    # Audit log stream view
                ├── books.html                         # Catalog view & Add Book modal
                ├── dashboard.html                     # Enterprise overview dashboard
                ├── fines.html                         # Fine payment view & transaction list
                ├── loans.html                         # Issue/return book view
                ├── members.html                       # Directory view
                ├── reservations.html                  # Reservation hold queue view
                └── fragments/
                    └── layout.html                    # Navigation sidebar fragment
```

---

## ⚙️ Database Switching (MySQL / PostgreSQL)

By default, the application runs on **H2 In-Memory DB**. To connect to **MySQL** or **PostgreSQL**:

1. Update `pom.xml` dependencies:
   ```xml
   <!-- MySQL Driver -->
   <dependency>
       <groupId>com.mysql</groupId>
       <artifactId>mysql-connector-j</artifactId>
       <scope>runtime</scope>
   </dependency>
   ```

2. Update `src/main/resources/application.properties`:
   ```properties
   spring.datasource.url=jdbc:mysql://localhost:3306/librarydb?useSSL=false&serverTimezone=UTC
   spring.datasource.username=root
   spring.datasource.password=yourpassword
   spring.jpa.database-platform=org.hibernate.dialect.MySQLDialect
   spring.jpa.hibernate.ddl-auto=update
   ```

---

## 🤝 License & Author
Developed as an Enterprise Java Spring Boot & Hibernate Application.
- **Author**: Antigravity AI & Engineering Team
- **License**: MIT License
