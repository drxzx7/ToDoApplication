# ToDoApp — Spring Boot Daily Task Management API

A RESTful backend application built with **Spring Boot**, **Spring Data JPA**, and **MySQL** to assign, retrieve, update, search, track, and delete tasks for the day.

---

## Features

- **Full CRUD Task Management** via `POST`, `GET`, `PUT`, `PATCH`, and `DELETE` endpoints
- **Bulk Operations**: Create multiple daily tasks in one call and bulk-clear completed (`CLOSED`) tasks
- **Daily Schedule Views**: Dedicated endpoints for tasks due **today**, **overdue** tasks, and **upcoming** tasks within the next *N* days
- **Priority & Category Tracking**: Classify tasks by priority (`LOW`, `MEDIUM`, `HIGH`, `URGENT`) and category (e.g., `Work`, `Personal`, `Study`, `Health`)
- **Partial Updates**: Quickly transition task status, mark a task complete (automatically recording `completedAt`), or change priority without sending the entire payload
- **Dynamic Search, Filtering, Sorting & Pagination**: Search across name, title, description, task text, and category with multi-criteria filters
- **Daily Productivity Summary**: Real-time analytics endpoint returning total, completed, pending, overdue, and due-today counts, completion rate percentage, and breakdowns by status and priority
- **Validation & Global Error Handling**: Bean Validation (`@Valid`) and `@RestControllerAdvice` returning structured JSON error payloads with accurate HTTP status codes (`400`, `404`, `500`)
- **Interactive API Documentation**: Built-in Swagger / OpenAPI UI via `springdoc-openapi`

---

## Tech Stack

- **Java**: 17
- **Framework**: Spring Boot (`4.0.8-SNAPSHOT`)
- **Modules**: Spring Web MVC, Spring Data JPA, Spring Boot Validation, Spring Boot DevTools
- **Databases**: MySQL (runtime) & H2 (in-memory for tests)
- **API Docs**: Springdoc OpenAPI UI (`2.8.9`)
- **Build Tool**: Maven (`mvnw` wrapper included)

---

## Project Structure

```text
src/
├── main/
│   ├── java/com/data/todoApp/
│   │   ├── TodoAppApplication.java
│   │   ├── Config/
│   │   │   ├── OpenApiConfig.java
│   │   │   └── WebConfig.java
│   │   ├── Controller/
│   │   │   └── ToDoController.java
│   │   ├── Dto/
│   │   │   ├── ErrorResponse.java
│   │   │   └── TaskSummaryResponse.java
│   │   ├── Entity/
│   │   │   └── ToDoEntity.java
│   │   ├── ExceptionHandling/
│   │   │   ├── IdNotFoundException.java
│   │   │   ├── NameNotFoundException.java
│   │   │   ├── TaskNotFoundException.java
│   │   │   └── ToDoAppGlobalExceptionHandler.java
│   │   ├── Repository/
│   │   │   └── ToDoRepository.java
│   │   └── Service/
│   │       └── ToDoAppService.java
│   └── resources/
│       └── application.properties
└── test/
    ├── java/com/data/todoApp/
    │   ├── TodoAppApplicationTests.java
    │   └── ToDoControllerIntegrationTest.java
    └── resources/
        └── application.properties
```

---

## Getting Started

### Prerequisites

- **JDK 17** or higher
- **MySQL 8.x** (for running the application locally)
- **Maven** (or use the included `./mvnw` / `mvnw.cmd` wrapper)

### Configuration

`src/main/resources/application.properties` reads database settings from environment variables with local defaults:

```properties
server.port=${SERVER_PORT:8383}
spring.datasource.url=${DB_URL:jdbc:mysql://localhost:3306/ToDoApplication?createDatabaseIfNotExist=true}
spring.datasource.username=${DB_USERNAME:root}
spring.datasource.password=${DB_PASSWORD:}
```

Set your MySQL password before starting the application:

```bash
# PowerShell
$env:DB_PASSWORD="your_mysql_password"

# Bash / macOS / Linux
export DB_PASSWORD="your_mysql_password"
```

### Run the Application

```bash
# Windows
.\mvnw.cmd spring-boot:run

# macOS / Linux
./mvnw spring-boot:run
```

The server starts on **`http://localhost:8383`**.

### Swagger UI

Once running, open the interactive API explorer in your browser:

- Swagger UI: `http://localhost:8383/swagger-ui.html`
- OpenAPI Spec: `http://localhost:8383/v3/api-docs`

### Run Tests

Tests use an isolated in-memory H2 database (no MySQL instance required):

```bash
# Windows
.\mvnw.cmd test

# macOS / Linux
./mvnw test
```

---

## API Reference

Base URL: `http://localhost:8383/todoapp`

### 1. Create / Assign Tasks (`POST`)

| Endpoint | Description |
| :--- | :--- |
| `POST /todoapp/createtasks` | Assign/create a new daily task (`201 Created`) |
| `POST /todoapp/createtasks/bulk` | Assign/create multiple tasks in a single request (`201 Created`) |

**Sample Request Body (`POST /todoapp/createtasks`)**

```json
{
  "name": "Alex",
  "age": 24,
  "title": "Finish Spring Boot API",
  "description": "Implement daily task endpoints and integration tests",
  "status": "ASSIGNED",
  "priority": "HIGH",
  "category": "Work",
  "dueDate": "2026-12-25",
  "todoTask": "Build REST API",
  "todoTotalNoOfTasksPerDay": 5,
  "todoDob": "2002-05-10",
  "todoProfession": "Software Engineer",
  "todoRole": "Backend Developer"
}
```

> **Note:** `status` defaults to `NEW`, `priority` defaults to `MEDIUM`, `category` defaults to `"General"`, `createdAt` defaults to today, and `todoDay`/`todoMonth`/`todoYear` are automatically populated from `dueDate` if omitted.

---

### 2. Retrieve, Filter, Search & Analytics (`GET`)

| Endpoint | Description |
| :--- | :--- |
| `GET /todoapp/getalltasks` | Retrieve all tasks |
| `GET /todoapp/gettasksbyid/{id}` | Retrieve a task by ID |
| `GET /todoapp/gettasksbyname/{name}` | Retrieve tasks assigned to a user (case-insensitive) |
| `GET /todoapp/gettasksbyage/{age}` | Retrieve tasks by user age |
| `GET /todoapp/gettasksbyusertasks/{todo_task}` | Retrieve tasks by task text (case-insensitive) |
| `GET /todoapp/gettasksbystatus/{status}` | Retrieve tasks by `TaskStatus` |
| `GET /todoapp/tasks/priority/{priority}` | Retrieve tasks by `TaskPriority` |
| `GET /todoapp/tasks/category/{category}` | Retrieve tasks by category (case-insensitive) |
| `GET /todoapp/tasks/today` | Retrieve tasks due today |
| `GET /todoapp/tasks/overdue` | Retrieve unclosed tasks whose `dueDate` is before today |
| `GET /todoapp/tasks/upcoming?days=7` | Retrieve tasks due within the next `N` days (default `7`) |
| `GET /todoapp/gettasks?page=0&size=10` | Retrieve paginated tasks |
| `GET /todoapp/sorttasksbyid` | Sort all tasks by ID |
| `GET /todoapp/sorttasksbyname` | Sort all tasks by name |
| `GET /todoapp/sorttasksbyage` | Sort all tasks by age (descending) |
| `GET /todoapp/sorttasksbyusertasks` | Sort all tasks by `todoTask` |
| `GET /todoapp/tasks/search` | Search & filter with pagination (`keyword`, `status`, `priority`, `category`, `dueDate`, `page`, `size`, `sortBy`, `direction`) |
| `GET /todoapp/tasks/summary` | Get daily task statistics, completion rate, and status/priority breakdowns |

**Sample `GET /todoapp/tasks/summary` Response**

```json
{
  "totalTasks": 10,
  "completedTasks": 4,
  "pendingTasks": 6,
  "overdueTasks": 1,
  "dueTodayTasks": 3,
  "completionRatePercentage": 40.0,
  "countByStatus": {
    "NEW": 2,
    "ASSIGNED": 2,
    "IN_PROGRESS": 2,
    "ON_HOLD": 0,
    "TO_BE_SCHEDULE": 0,
    "CLOSED": 4
  },
  "countByPriority": {
    "LOW": 2,
    "MEDIUM": 4,
    "HIGH": 3,
    "URGENT": 1
  }
}
```

---

### 3. Update Tasks (`PUT` & `PATCH`)

| Endpoint | Description |
| :--- | :--- |
| `PUT /todoapp/updatetasksbyid/{id}` | Full update of a task by ID |
| `PUT /todoapp/updatetasksbyname/{name}` | Update tasks matching user name |
| `PUT /todoapp/updatetasksbyusertasks/{todo_task}` | Update tasks matching `todoTask` |
| `PATCH /todoapp/tasks/{id}/status?status=IN_PROGRESS` | Update only the task status |
| `PATCH /todoapp/tasks/{id}/complete` | Mark a task as `CLOSED` and record `completedAt` |
| `PATCH /todoapp/tasks/{id}/priority?priority=URGENT` | Update only the task priority |

---

### 4. Delete Tasks (`DELETE`)

| Endpoint | Description |
| :--- | :--- |
| `DELETE /todoapp/deletetasksbyid/{id}` | Delete a task by ID |
| `DELETE /todoapp/deletetasksbyname/{name}` | Delete tasks by user name |
| `DELETE /todoapp/deletetasksbyage/{age}` | Delete tasks by user age |
| `DELETE /todoapp/deletebyusertasks/{todo_task}` | Delete tasks by task text |
| `DELETE /todoapp/tasks/closed` | Delete all completed (`CLOSED`) tasks |
| `DELETE /todoapp/deletealltasks` | Delete all tasks |

---

## Enums Reference

- **`TaskStatus`**: `NEW`, `ASSIGNED`, `IN_PROGRESS`, `ON_HOLD`, `TO_BE_SCHEDULE`, `CLOSED`
- **`TaskPriority`**: `LOW`, `MEDIUM`, `HIGH`, `URGENT`

---

## Error Responses

Missing resources and invalid inputs return structured JSON payloads:

```json
{
  "timestamp": "2026-12-25T19:50:00",
  "status": 404,
  "error": "Not Found",
  "message": "TASK INFO NOT FOUND FOR ID: 99",
  "path": "/todoapp/gettasksbyid/99",
  "validationErrors": null
}
```
