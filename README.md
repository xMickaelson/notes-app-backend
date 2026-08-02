# 📒 Notes Sharing Application - Backend

A secure and scalable REST API for a collaborative Notes Sharing Application built with **Spring Boot**. The application
allows users to create, manage, organize, and securely share notes with other users using role-based permissions.

---

## 🚀 Features

### 🔐 Authentication & Security

* User Registration
* User Login
* JWT Authentication
* Refresh Token Support
* Secure Logout
* BCrypt Password Encryption
* Stateless Authentication using Spring Security

---

### 📝 Notes Management

* Create Notes
* Update Notes
* Delete Notes (Soft Delete)
* Archive Notes
* Search Notes by Title and Content
* Pagination
* Sorting

---

### 🤝 Note Sharing

* Share Notes with Other Users
* Permission-Based Access

    * READ
    * EDIT
* Update Sharing Permissions
* Remove Shared Access
* View Notes Shared With You
* Prevent Self-Sharing

---

### 🏷️ Tags

* Create Tags
* Update Tags
* Delete Tags
* Assign Multiple Tags to Notes
* Retrieve Notes with Associated Tags

---

### 🔒 Authorization

* Owner Authorization
* Shared User Authorization
* Permission Validation for Every Protected Endpoint
* Centralized Authorization Service

---

### ⚠️ Exception Handling

* Global Exception Handler
* Custom Exceptions
* Validation Error Handling
* Consistent Error Response Format

---

### 📖 API Documentation

* Swagger / OpenAPI Integration
* Interactive API Testing
* JWT Authentication Support in Swagger UI

---

## 🛠️ Tech Stack

| Category           | Technology                  |
|--------------------|-----------------------------|
| Language           | Java 17                     |
| Framework          | Spring Boot 3               |
| Security           | Spring Security, JWT        |
| Database           | MySQL                       |
| ORM                | Spring Data JPA / Hibernate |
| Build Tool         | Maven                       |
| Database Migration | Flyway                      |
| Documentation      | Swagger (OpenAPI)           |
| Validation         | Jakarta Validation          |

---

## 📂 Project Structure

```
src/main/java
│
├── auth
├── config
├── exception
├── handler
├── note
├── noteShare
├── refreshToken
├── security
├── tag
├── user
└── util
```

---

## 🔑 Authentication Flow

```
Register
      │
      ▼
 Login
      │
      ▼
 Access Token + Refresh Token
      │
      ▼
Authenticated Requests
      │
      ▼
Refresh Access Token
      │
      ▼
 Logout
```

---

## 📌 Authorization Rules

| Action       | Owner | Shared (READ) | Shared (EDIT) |
|--------------|:-----:|:-------------:|:-------------:|
| View Note    |   ✅   |       ✅       |       ✅       |
| Edit Note    |   ✅   |       ❌       |       ✅       |
| Delete Note  |   ✅   |       ❌       |       ❌       |
| Archive Note |   ✅   |       ❌       |       ❌       |
| Share Note   |   ✅   |       ❌       |       ❌       |
| Remove Share |   ✅   |       ❌       |       ❌       |

---

## 📚 API Modules

* Authentication
* Notes
* Note Sharing
* Tags

---

## ▶️ Running the Application

### Clone Repository

```bash
git clone <repository-url>
cd notes-sharing-application
```

### Configure Database

Update the database configuration in:

```
src/main/resources/application.properties
```

### Run Flyway Migrations

The migrations will execute automatically on application startup.

### Start Application

```bash
mvn spring-boot:run
```

---

## 📖 Swagger

After starting the application:

```
http://localhost:8080/swagger-ui/index.html
```

---

## 📈 Future Enhancements

* Rich Text Editor
* File Attachments
* Real-Time Collaboration (WebSockets)
* Version History
* Email Notifications
* Docker Support
* CI/CD Pipeline
* Redis Caching
* Unit & Integration Tests

---## Database ER Diagram

```mermaid
erDiagram

USER ||--o{ NOTE : owns
USER ||--o{ REFRESH_TOKEN : has
USER }o--o{ ROLE : assigned
NOTE ||--o{ NOTE_SHARE : shared
USER ||--o{ NOTE_SHARE : receives
NOTE }o--o{ TAG : tagged_with

USER {
    bigint id
    string name
    string email
}

NOTE {
    bigint id
    string title
    text content
}

TAG {
    bigint id
    string name
}
```

## 👨‍💻 Author

**Satyam Singh**

Built as a full-stack portfolio project using Spring Boot and Angular.
