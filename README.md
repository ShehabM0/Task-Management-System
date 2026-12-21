# Task Management System

A RESTful task management API built with Spring Boot. Users can register, authenticate with JWT, create and manage tasks, assign tasks to other users, track task status, and comment on tasks.

## Features

- User registration and JWT-based authentication
- Create and list tasks with filtering by author and assignee
- Assign tasks to other users (or unassign them)
- Update task status (`CREATED`, `IN_PROGRESS`, `COMPLETED`)
- Add and list comments on tasks
- Request validation and consistent JSON error responses
- Stateless security with Spring Security

## Tech Stack

- Java 17
- Spring Boot 3.5
- Spring Security + JWT (JJWT)
- Spring Data JPA
- H2 database
- Gradle

## Getting Started

### Prerequisites

- Java 17 or newer
- The Gradle wrapper (`./gradlew`) is included — no separate Gradle install needed

### Configuration

The application requires a `JWT_SECRET` environment variable (used to sign JWTs).
Create a `.env` file in the project root (see `.env.example`):

```bash
JWT_SECRET=your-secret-key
```

`./gradlew bootRun` loads variables from `.env` automatically. If you run the app another way, export `JWT_SECRET` in your shell or IDE run configuration.

### Run

```bash
./gradlew bootRun
```

The API is available at `http://localhost:8080`.

### Build

```bash
./gradlew build
```

The H2 database is stored in `./tms_db` and is created automatically on first run.

## API Overview

| Method | Endpoint | Auth | Description |
|---|---|---|---|
| `POST` | `/api/accounts` | Public | Register a new user (`email`, `password`) |
| `POST` | `/api/auth/token` | Basic | Obtain a JWT for the authenticated user |
| `POST` | `/api/tasks` | Bearer JWT | Create a task (`title`, `description`) |
| `GET` | `/api/tasks` | Bearer JWT | List tasks; optional `author` and `assignee` query params |
| `PUT` | `/api/tasks/{taskId}/assign` | Bearer JWT | Assign a task to an email, or `"none"` to unassign |
| `PUT` | `/api/tasks/{taskId}/status` | Bearer JWT | Update task status |
| `POST` | `/api/tasks/{taskId}/comments` | Bearer JWT | Add a comment (`text`) |
| `GET` | `/api/tasks/{taskId}/comments` | Bearer JWT | List comments for a task |

## Project Structure

```text
src/
└── taskmanagement/
    ├── Application.java
    ├── comment/       # Task comments (entity, controller, service, repository, DTOs)
    ├── config/        # Security configuration
    ├── exception/     # Custom exceptions, global handler, error DTOs
    ├── security/      # User details service and JWT filter/util
    ├── task/          # Tasks (entity, controller, service, repository, DTOs, status)
    └── user/          # Users (entity, controller, service, repository, DTOs)
```
