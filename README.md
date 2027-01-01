# AI-TeamOS — AI Operating System for Teams

A full-stack team collaboration and task management platform built to simplify workspace management, team coordination, and task tracking.

## Overview

AI-TeamOS is a web-based application that helps teams manage workspaces, collaborate with members, organize tasks, and monitor workspace activities through a centralized dashboard.

## Features

- **User Authentication:** Secure registration and login using JWT.
- **Workspace Management:** Create, update, and manage workspaces.
- **Team Management:** Add and remove workspace members with role-based permissions.
- **Role-Based Access Control:** Owner, Admin, and Member permissions.
- **Task Management:** Create, update, assign, and delete tasks.
- **Task Priorities:** LOW, MEDIUM, and HIGH.
- **Task Status Tracking:** TODO, IN_PROGRESS, and COMPLETED.
- **Task Filtering:** Search and filter tasks.
- **Activity Tracking:** View workspace activity history.
- **Responsive Dashboard:** Interface designed for desktop and mobile screens.

## Tech Stack

### Backend
- Java 21
- Spring Boot
- Spring Security
- Spring Data JPA
- Hibernate
- JWT Authentication
- Maven

### Frontend
- React
- Vite
- JavaScript
- HTML5
- CSS3

### Database
- MySQL

### Tools
- Git and GitHub
- Postman
- VS Code / Eclipse

## Project Structure

```text
AI-TeamOS/
├── backend/
│   └── team-os-backend/
│       └── src/
├── frontend/
│   ├── public/
│   ├── src/
│   │   ├── components/
│   │   ├── services/
│   │   ├── App.jsx
│   │   └── App.css
│   └── package.json
└── README.md
```

## Getting Started

### Prerequisites

- Java 21
- Maven
- Node.js and npm
- MySQL
- Git

### 1. Clone the Repository

```bash
git clone https://github.com/AsmitaRathod04/AI-TeamOS.git
cd AI-TeamOS
```

### 2. Configure the Database

Create a MySQL database:

```sql
CREATE DATABASE ai_team_os;
```

Configure your database credentials and JWT secret in the backend environment configuration. Do not commit passwords or secret keys to GitHub.

### 3. Run the Backend

Open a terminal:

```bash
cd backend/team-os-backend
```

Run:

```bash
mvn spring-boot:run
```

Backend runs at:

`http://localhost:8080`

### 4. Run the Frontend

Open another terminal:

```bash
cd frontend
npm install
npm run dev
```

Frontend runs at:

`http://localhost:5173`

## Application Modules

| Module | Description |
|---|---|
| Authentication | Registration, login and JWT security |
| Workspaces | Workspace creation and management |
| Members | Member management and permissions |
| Tasks | Task creation, assignment and tracking |
| Activities | Workspace activity history |

## Future Improvements

- AI-powered task recommendations
- Smart task prioritization
- Team productivity insights
- Cloud deployment
- Real-time team collaboration

## Author

**Asmita Ashok Rathod**

GitHub: [AsmitaRathod04](https://github.com/AsmitaRathod04)

---

*Built as a full-stack software development project using Java, Spring Boot, React, and MySQL.*