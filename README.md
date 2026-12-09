# DevConnect

A Spring Boot REST API backend for **DevConnect** — a platform for developers to showcase their profiles and skills, create collaborative software projects, and connect with project teams.

## Tech Stack

- **Language:** Java 17
- **Framework:** Spring Boot 4.1.2 (`spring-boot-starter-webmvc`, `spring-boot-starter-data-jpa`, `spring-boot-starter-validation`)
- **Database:** PostgreSQL with Hibernate ORM & HikariCP connection pooling
- **Build Tool:** Maven (with included Maven Wrapper `mvnw` / `mvnw.cmd`)

## Project Structure

```text
src/main/java/com/devconnect/DevConnect/
├── DevConnectApplication.java          # Spring Boot entry point
├── controller/
│   ├── HealthController.java           # Health & service status endpoints
│   ├── DeveloperController.java        # REST endpoints for developers (/api/v1/developers)
│   └── ProjectController.java          # REST endpoints for projects (/api/v1/projects)
├── dto/developer/
│   └── CreateDeveloperRequest.java     # Validated request DTO for creating developer profiles
├── model/
│   ├── Developer.java                  # Developer JPA entity
│   ├── Project.java                    # Project JPA entity
│   ├── ProjectMember.java              # Join entity linking developers, projects, and roles
│   ├── ProjectMemberRole.java          # Role enum (ADMIN, MENTOR, MEMBER)
│   └── Skill.java                      # Skill JPA entity
├── repository/
│   └── DeveloperRepository.java        # Spring Data JPA repository for Developer
└── service/
    ├── DeveloperService.java
    ├── ProjectService.java
    └── impl/
        ├── DeveloperServiceImpl.java
        └── ProjectServiceImpl.java
```

## Data Model

- **Developer (`developers`)**: Stores developer profile details (`name`, `email`, `phoneNumber`, `bio`, `city`, `linkedInURL`, `githubInURL`, `yearsOfExperience`, timestamps), associated `skills` (`developer_skills`), owned projects, and joined projects.
- **Project (`projects`)**: Stores project metadata (`projectTitle`, `projectDescription`, `gitHubUrl`, `projectCreatedAt`), `projectOwner`, `techStack` (`project_tech_stack`), `skills` (`project_skills`), and `members`.
- **Skill (`skills`)**: Represents technical skills with a unique `name` and optional `category`.
- **ProjectMember (`project_members`)**: Models membership between a `Developer` and a `Project` with a `ProjectMemberRole` (`ADMIN`, `MENTOR`, `MEMBER`) and `joinedAt` timestamp.

## API Endpoints

### Health & Status
| Method | Endpoint | Description |
| :--- | :--- | :--- |
| `GET` | `/health` | Basic liveness check |
| `GET` | `/api/v1/status` | Returns service name, status, version, and timestamp |

### Developers (`/api/v1/developers`)
| Method | Endpoint | Description |
| :--- | :--- | :--- |
| `GET` | `/api/v1/developers` | Retrieve all developers |
| `GET` | `/api/v1/developers/{id}` | Retrieve a developer by ID |
| `GET` | `/api/v1/developers/search?skill=...` | Search developers by skill |
| `POST` | `/api/v1/developers` | Create a new developer profile |
| `PUT` | `/api/v1/developers/{id}` | Replace an existing developer profile |
| `PATCH` | `/api/v1/developers/{id}` | Partially update a developer profile |

### Projects (`/api/v1/projects`)
| Method | Endpoint | Description |
| :--- | :--- | :--- |
| `GET` | `/api/v1/projects` | Retrieve all projects |
| `GET` | `/api/v1/projects/{projectId}` | Retrieve a project by ID |
| `GET` | `/api/v1/projects/search?skill=...` | Search projects by skill |
| `GET` | `/api/v1/projects/developer/{developerId}` | Retrieve projects associated with a developer |
| `POST` | `/api/v1/projects` | Create a new project |
| `PUT` | `/api/v1/projects/{projectId}` | Replace an existing project |
| `PATCH` | `/api/v1/projects/{projectId}` | Partially update a project |

## Getting Started

### Prerequisites
- Java 17+
- PostgreSQL running locally on port `5432`

### Database Configuration
The application uses a local PostgreSQL database by default. Configure the credentials with environment variables:
- **URL:** `jdbc:postgresql://localhost:5432/devconnectc`
- **Username:** `devconnect_c`
- **Password:** Set `DB_PASSWORD` to your PostgreSQL password.
- **DDL Auto:** `update`

Ensure the database and user exist before starting the application. You can optionally override the URL and username with `DB_URL` and `DB_USERNAME`.

### Running the Application
On Windows:
```powershell
$env:DB_PASSWORD = "your-postgresql-password"
.\mvnw.cmd spring-boot:run
```

On macOS / Linux:
```bash
export DB_PASSWORD="your-postgresql-password"
./mvnw spring-boot:run
```

The server starts on `http://localhost:8080`.

## Current Status

> **Note:** This repository is an active work-in-progress transitioning from in-memory storage to PostgreSQL with Spring Data JPA (some service and controller methods in `DeveloperController`, `DeveloperServiceImpl`, and `ProjectServiceImpl` are mid-refactor).
