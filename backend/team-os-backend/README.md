# AI-TeamOS Backend

**An AI-Powered Operating System for Team Collaboration**

AI-TeamOS is a team collaboration backend application built with Java and Spring Boot. It provides secure authentication, workspace management, team member management, and task management through REST APIs.

## Tech Stack

- Java 21
- Spring Boot
- Spring Data JPA
- Hibernate
- Spring Security
- JWT Authentication
- MySQL
- Maven
- REST APIs

## Features

### 1. Authentication & Security
- User registration and login
- BCrypt password encryption
- JWT-based authentication
- Stateless security configuration
- Protected API endpoints

### 2. Workspace Management
- Create workspaces
- View personal workspaces
- Update workspace details
- Delete workspaces
- Owner-based access control

### 3. Workspace Member Management
- Add workspace members
- View workspace members
- Update member roles
- Remove members
- Owner, Admin and Member permissions

### 4. Task Management
- Create, update and delete tasks
- Assign tasks to workspace members
- Update task status
- Set task priority and due date
- Search tasks by title
- Filter tasks by status and priority
- Paginated task listing
- View assigned tasks

## Project Structure

```text
team-os-backend/
├── src/
│   ├── main/
│   │   ├── java/com/asmita/teamos/
│   │   │   ├── config/
│   │   │   ├── controller/
│   │   │   ├── dto/
│   │   │   ├── entity/
│   │   │   ├── repository/
│   │   │   ├── security/
│   │   │   └── service/
│   │   └── resources/
│   │       └── application.properties
│   └── test/
├── mvnw
├── mvnw.cmd
├── pom.xml
└── README.md
```

## Database Configuration

This project uses MySQL.

Create a database:

```sql
CREATE DATABASE ai_team_os;
```

Configure the following environment variables:

- `DB_PASSWORD` — MySQL password
- `JWT_SECRET` — Base64-encoded JWT signing secret

Configure the database connection in `application.properties` using environment variables. Never commit real credentials or JWT secrets to GitHub.

## Running the Application

**Prerequisites:**
- Java 21
- Maven
- MySQL Server

Clone the repository:

```bash
git clone YOUR_GITHUB_REPOSITORY_URL
```

Navigate to the backend directory:

```bash
cd team-os-backend
```

Run the application using Maven:

```bash
mvn spring-boot:run
```

The backend runs on:

```text
http://localhost:8080
```

## API Endpoints

| Method | Endpoint | Description |
|---|---|---|
| POST | `/api/auth/register` | Register user |
| POST | `/api/auth/login` | Login user |
| GET | `/api/health` | Health check |
| GET | `/api/protected` | Protected endpoint |
| POST | `/api/workspaces` | Create workspace |
| GET | `/api/workspaces/my` | List my workspaces |
| PUT | `/api/workspaces/{id}` | Update workspace |
| DELETE | `/api/workspaces/{id}` | Delete workspace |
| POST | `/api/workspaces/{workspaceId}/tasks` | Create task |
| GET | `/api/workspaces/{workspaceId}/tasks` | List workspace tasks |
| GET | `/api/tasks/my-assigned` | List assigned tasks |

Additional task endpoints support assignment, status updates, filtering, searching, pagination and deletion.

## Security

AI-TeamOS uses Spring Security and JWT authentication to protect application endpoints. Workspace-level authorization controls access according to user roles.

## Testing

Core REST API functionality and role-based access permissions have been manually tested using Postman.

## Project Status

Backend core functionality implemented. Frontend integration and further enhancements are planned.

---

**Developed as a Java Backend Development Project.**