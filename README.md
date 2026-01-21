# Task and Booking Management System

A complete form-based task/booking approval web application built with Java 21, Spring Boot 3.x, and vanilla JavaScript.

## Features

- **Authentication & Authorization**: Session-based authentication with role-based access control (ADMIN, MANAGER, USER)
- **Task Management**: Create, view, filter, and sort tasks
- **Approval Workflow**: Managers and admins can approve/reject pending tasks
- **Dashboard**: Real-time statistics and task overview
- **CSV Export**: Export filtered task lists to CSV
- **Responsive UI**: Clean, modern interface with vanilla JavaScript (no frameworks)

## Tech Stack

### Backend
- **Java 21**
- **Spring Boot 3.2.1**
- **Spring Security** (session-based with form login)
- **Spring Data JPA**
- **H2 Database** (in-memory)
- **Maven** (build tool)

### Frontend
- **HTML5**
- **CSS3**
- **Vanilla JavaScript** (no frameworks)
- **Fetch API** for REST calls

## Prerequisites

- **Java 21** or higher
- **Maven 3.6+**
- No additional database setup required (uses H2 in-memory)

## Getting Started

### 1. Clone or Download the Repository

```bash
cd task-booking-management
```

### 2. Build the Project

```bash
mvn clean install
```

### 3. Run the Application

```bash
mvn spring-boot:run
```

The application will start on `http://localhost:8080`

### 4. Access the Application

Open your browser and navigate to:
```
http://localhost:8080
```

You will be redirected to the login page.

## Sample User Accounts

The application comes pre-configured with the following test accounts:

| Username  | Password | Role    | Description                                      |
|-----------|----------|---------|--------------------------------------------------|
| admin     | password | ADMIN   | Full access to all features                      |
| manager1  | password | MANAGER | Can approve/reject tasks, view all tasks         |
| user1     | password | USER    | Can create tasks, view own tasks only            |
| user2     | password | USER    | Can create tasks, view own tasks only            |

## Application Structure

```
src/
├── main/
│   ├── java/com/taskmanagement/
│   │   ├── TaskBookingManagementApplication.java   # Main application class
│   │   ├── config/
│   │   │   ├── DataInitializer.java               # Seeds initial data
│   │   │   └── SecurityConfig.java                # Security configuration
│   │   ├── controller/
│   │   │   ├── DashboardController.java           # Dashboard stats API
│   │   │   ├── TaskController.java                # Task CRUD & approval API
│   │   │   ├── UserController.java                # User API
│   │   │   └── WebController.java                 # Page routing
│   │   ├── dto/
│   │   │   ├── ApprovalRequest.java
│   │   │   ├── CreateTaskRequest.java
│   │   │   ├── TaskResponse.java
│   │   │   └── UserResponse.java
│   │   ├── exception/
│   │   │   └── GlobalExceptionHandler.java        # Global error handling
│   │   ├── model/
│   │   │   ├── entity/
│   │   │   │   ├── Task.java                      # Task entity
│   │   │   │   └── User.java                      # User entity
│   │   │   └── enums/
│   │   │       ├── Priority.java                  # LOW, MEDIUM, HIGH
│   │   │       ├── Role.java                      # USER, MANAGER, ADMIN
│   │   │       └── TaskStatus.java                # PENDING, APPROVED, REJECTED
│   │   ├── repository/
│   │   │   ├── TaskRepository.java
│   │   │   └── UserRepository.java
│   │   └── service/
│   │       ├── TaskService.java                   # Business logic
│   │       └── UserService.java
│   └── resources/
│       ├── application.properties                 # Configuration
│       └── static/                                # Frontend files
│           ├── css/
│           │   └── style.css
│           ├── js/
│           │   └── utils.js
│           ├── create-task.html
│           ├── dashboard.html
│           ├── login.html
│           └── tasks.html
└── test/
    └── java/com/taskmanagement/
        └── service/
            └── TaskServiceTest.java               # Unit tests
```

## REST API Endpoints

### Authentication
- `POST /login` - Login with username and password
- `GET /logout` - Logout

### Tasks
- `POST /tasks` - Create a new task
- `GET /tasks` - Get all tasks (with optional filters)
  - Query params: `status`, `sortBy`, `sortDir`, `assignedUserId`
- `GET /tasks/{id}` - Get a specific task
- `PUT /tasks/{id}/approve` - Approve or reject a task
- `GET /tasks/export.csv` - Export tasks to CSV

### Users
- `GET /users` - Get all users
- `GET /users/current` - Get current logged-in user

### Dashboard
- `GET /dashboard/stats` - Get dashboard statistics

## API Examples

### Create a Task

```bash
curl -X POST http://localhost:8080/tasks \
  -H "Content-Type: application/json" \
  -b cookies.txt \
  -d '{
    "title": "Complete project documentation",
    "description": "Write comprehensive README",
    "scheduledDateTime": "2026-02-15T14:30:00",
    "priority": "HIGH",
    "assignedUserId": 3
  }'
```

### Get All Tasks

```bash
curl -X GET http://localhost:8080/tasks \
  -b cookies.txt
```

### Get Pending Tasks Sorted by Priority

```bash
curl -X GET "http://localhost:8080/tasks?status=PENDING&sortBy=priority&sortDir=desc" \
  -b cookies.txt
```

### Approve a Task

```bash
curl -X PUT http://localhost:8080/tasks/1/approve \
  -H "Content-Type: application/json" \
  -b cookies.txt \
  -d '{
    "decision": "APPROVE",
    "comment": "Looks good!"
  }'
```

### Reject a Task

```bash
curl -X PUT http://localhost:8080/tasks/1/approve \
  -H "Content-Type: application/json" \
  -b cookies.txt \
  -d '{
    "decision": "REJECT",
    "comment": "Needs more details"
  }'
```

### Export Tasks to CSV

```bash
curl -X GET "http://localhost:8080/tasks/export.csv?status=APPROVED" \
  -b cookies.txt \
  -o tasks.csv
```

## Key Features Explained

### Role-Based Access Control

- **USER**: Can create tasks, view only their assigned tasks
- **MANAGER**: Can approve/reject tasks, view all tasks
- **ADMIN**: Full access to all features

### Task Workflow

1. Any authenticated user can create a task
2. Task starts with status `PENDING`
3. Only MANAGER or ADMIN can approve/reject
4. Status transitions: `PENDING` → `APPROVED` or `REJECTED`
5. Tasks cannot be modified once approved/rejected

### Priority Sorting

Priority enum has custom ordering: HIGH (3) > MEDIUM (2) > LOW (1)

### Notification Simulation

When a task is approved/rejected, a log message is generated:
```
NOTIFY: Task {id} for {assignedUser} {approved|rejected} by {manager}
```

## Database Configuration

### Current: H2 In-Memory

The application uses H2 in-memory database by default. Data is reset on each restart.

To access H2 console:
- URL: http://localhost:8080/h2-console
- JDBC URL: `jdbc:h2:mem:taskdb`
- Username: `sa`
- Password: (leave blank)

### Switching to MySQL

Update `application.properties`:

```properties
spring.datasource.url=jdbc:mysql://localhost:3306/taskdb
spring.datasource.username=root
spring.datasource.password=yourpassword
spring.datasource.driver-class-name=com.mysql.cj.jdbc.Driver
spring.jpa.database-platform=org.hibernate.dialect.MySQLDialect
```

Add MySQL dependency to `pom.xml`:

```xml
<dependency>
    <groupId>com.mysql</groupId>
    <artifactId>mysql-connector-j</artifactId>
    <scope>runtime</scope>
</dependency>
```

### Switching to PostgreSQL

Update `application.properties`:

```properties
spring.datasource.url=jdbc:postgresql://localhost:5432/taskdb
spring.datasource.username=postgres
spring.datasource.password=yourpassword
spring.datasource.driver-class-name=org.postgresql.Driver
spring.jpa.database-platform=org.hibernate.dialect.PostgreSQLDialect
```

Add PostgreSQL dependency to `pom.xml`:

```xml
<dependency>
    <groupId>org.postgresql</groupId>
    <artifactId>postgresql</artifactId>
    <scope>runtime</scope>
</dependency>
```

## Running Tests

```bash
mvn test
```

Tests cover:
- Task creation with default PENDING status
- Approval/rejection by MANAGER and ADMIN
- Access denial for USER role
- Status transition validation
- Field preservation and validation

## Production Considerations

1. **Security**:
   - Change default passwords
   - Enable HTTPS
   - Configure CSRF for production
   - Use secure session cookies

2. **Database**:
   - Switch to persistent database (MySQL/PostgreSQL)
   - Configure connection pooling
   - Set up database backups

3. **Logging**:
   - Configure appropriate log levels
   - Set up log aggregation
   - Monitor application metrics

4. **Performance**:
   - Enable database indexes
   - Configure caching
   - Optimize query performance

## Troubleshooting

### Port Already in Use

If port 8080 is already in use, change it in `application.properties`:

```properties
server.port=8081
```

### Login Issues

- Ensure you're using the correct credentials
- Check browser console for errors
- Verify session cookies are enabled

### Database Issues

- H2 console: http://localhost:8080/h2-console
- Check application logs for JPA errors
- Verify data initialization logs on startup

## License

This project is provided as-is for educational and demonstration purposes.

## Support

For issues or questions, please check the WORKFLOW.md file for detailed information about the approval process and system architecture.
