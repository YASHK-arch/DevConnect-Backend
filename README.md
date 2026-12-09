# DevConnect (Group C)

A Spring Boot REST API backend for **DevConnect** — a platform for developers to showcase their profiles and skills, create collaborative software projects, and connect with project teams.

## Tech Stack

- **Language:** Java 17
- **Framework:** Spring Boot 4.1.2 (`spring-boot-starter-webmvc`, `spring-boot-starter-data-jpa`, `spring-boot-starter-validation`)
- **Database:** PostgreSQL with Hibernate ORM & HikariCP connection pooling
- **Build Tool:** Maven (with included Maven Wrapper `mvnw` / `mvnw.cmd`)

## Project Structure

```text
src/main/java/com/devconnect/DevConnect/
├── DevConnectApplication.java                  # Spring Boot entry point
├── controller/
│   ├── HealthController.java                   # Health & service status endpoints
│   ├── DeveloperController.java                # REST endpoints for developers (/api/v1/developers)
│   └── ProjectController.java                  # REST endpoints for projects (/api/v1/projects)
├── dto/
│   ├── developer/
│   │   ├── CreateDeveloperRequest.java
│   │   ├── ReplaceDeveloperRequest.java
│   │   ├── PatchDeveloperRequest.java
│   │   ├── DeveloperResponse.java
│   │   └── DeveloperSummaryResponse.java
│   └── project/
│       ├── CreateProjectRequest.java
│       ├── ReplaceProjectRequest.java
│       ├── PatchProjectRequest.java
│       ├── ProjectMemberRequest.java
│       ├── ProjectMemberResponse.java
│       └── ProjectResponse.java
├── exception/
│   ├── BadRequestException.java
│   ├── DuplicateResourceException.java
│   ├── ResourceNotFoundException.java
│   └── GlobalExceptionHandler.java
├── mapper/
│   ├── DeveloperMapper.java
│   └── ProjectMapper.java
├── model/
│   ├── Developer.java
│   ├── Project.java
│   ├── ProjectMember.java
│   ├── ProjectMemberRole.java                  # ADMIN, MENTOR, MEMBER
│   └── Skill.java
├── repository/
│   ├── DeveloperRepository.java
│   ├── ProjectRepository.java
│   └── SkillRepository.java
└── service/
    ├── DeveloperService.java
    ├── ProjectService.java
    └── impl/
        ├── DeveloperServiceImpl.java
        ├── ProjectServiceImpl.java
        └── SkillResolver.java
```

## Getting Started

### Prerequisites
- Java 17+
- PostgreSQL running locally on port `5432` (or Docker)

### Database Configuration
`src/main/resources/application.properties` uses:
- **URL:** `${DB_URL:jdbc:postgresql://localhost:5432/devconnectc}`
- **Username:** `${DB_USERNAME:devconnect_c}`
- **Password:** `${DB_PASSWORD}` (do not commit passwords)
- **DDL Auto:** `update`

Example Docker PostgreSQL setup:
```powershell
docker run -d --name devconnect-postgres `
  -e POSTGRES_DB=devconnectc `
  -e POSTGRES_USER=devconnect_c `
  -e POSTGRES_PASSWORD=devconnect_pass `
  -p 5432:5432 postgres:17
```

### Running the Application
On Windows PowerShell (pass `-Duser.timezone=Asia/Kolkata` on Windows systems where JVM defaults to `Asia/Calcutta`):
```powershell
$env:DB_PASSWORD = "your-postgresql-password"
.\mvnw.cmd spring-boot:run "-Dspring-boot.run.jvmArguments=-Duser.timezone=Asia/Kolkata"
```

If port `8080` is occupied locally, run on `8081`:
```powershell
$env:DB_PASSWORD = "your-postgresql-password"
.\mvnw.cmd spring-boot:run "-Dspring-boot.run.jvmArguments=-Duser.timezone=Asia/Kolkata" "-Dspring-boot.run.arguments=--server.port=8081"
```

## API Endpoints

### Health & Status
| Method | Endpoint | Statuses | Description |
| :--- | :--- | :--- | :--- |
| `GET` | `/health` | `200` | Basic liveness check |
| `GET` | `/api/v1/status` | `200` | Returns service name, status, version, and timestamp |

### Developers (`/api/v1/developers`)
| Method | Endpoint | Statuses | Description |
| :--- | :--- | :--- | :--- |
| `GET` | `/api/v1/developers` | `200` | List all developers (`List<DeveloperResponse>`) |
| `GET` | `/api/v1/developers/{id}` | `200`, `404` | Retrieve a developer by ID |
| `GET` | `/api/v1/developers/search?skill=...` | `200`, `400` | Case-insensitive search by skill name |
| `POST` | `/api/v1/developers` | `201`, `400`, `409` | Create a developer profile |
| `PUT` | `/api/v1/developers/{id}` | `200`, `400`, `404`, `409` | Full replacement of a developer profile |
| `PATCH` | `/api/v1/developers/{id}` | `200`, `400`, `404`, `409` | Partial update of a developer profile |

### Projects (`/api/v1/projects`)
| Method | Endpoint | Statuses | Description |
| :--- | :--- | :--- | :--- |
| `GET` | `/api/v1/projects` | `200` | List all projects (`List<ProjectResponse>`) |
| `GET` | `/api/v1/projects/{projectId}` | `200`, `404` | Retrieve a project by ID |
| `GET` | `/api/v1/projects/search?skill=...` | `200`, `400` | Case-insensitive search across project `skills` and `techStack` |
| `GET` | `/api/v1/projects/developer/{developerId}` | `200`, `404` | Retrieve projects owned by or joined by a developer |
| `POST` | `/api/v1/projects` | `201`, `400`, `404`, `409` | Create a new project |
| `PUT` | `/api/v1/projects/{projectId}` | `200`, `400`, `404`, `409` | Full replacement of an existing project |
| `PATCH` | `/api/v1/projects/{projectId}` | `200`, `400`, `404`, `409` | Partial update of an existing project |

## Request & Response DTO Contracts

### Developer DTOs
- **`CreateDeveloperRequest` / `ReplaceDeveloperRequest`**:
  - Required: `name`, `email` (unique), `phoneNumber` (unique), `bio`
  - Optional: `city`, `skills` (`List<String>`), `yearsOfExperience` (`Double`, `0..60`), `githubUrl`, `linkedInUrl`
  - On `PUT`, omitted optional fields overwrite existing values with `null` / empty list.
- **`PatchDeveloperRequest`**:
  - All fields optional. Omitted fields remain unchanged.
  - Explicit `null` on nullable fields (`city`, `yearsOfExperience`, `githubUrl`, `linkedInUrl`) clears the field to `null`; explicit `null` or `[]` on `skills` clears skills.
  - Explicit `null` or blank on required non-nullable fields (`name`, `email`, `phoneNumber`, `bio`) returns `400 Bad Request`.
- **`DeveloperResponse`**:
  - Returns `id`, `name`, `email`, `phoneNumber`, `bio`, `city`, `skills`, `linkedInUrl`, `githubUrl`, `yearsOfExperience`, `ownedProjectIds`, `joinedProjectIds`, `createdAt`, `updatedAt`.

### Project DTOs
- **`CreateProjectRequest` / `ReplaceProjectRequest`**:
  - Required: `projectTitle` (unique per owner), `projectDescription`, `ownerId` (resolved to `Developer`)
  - Optional: `skills` (`List<String>`), `techStack` (`List<String>` resolved to `Skill` entities), `gitHubUrl`, `members` (`List<ProjectMemberRequest>` with `developerId` and `role`: `ADMIN`, `MENTOR`, or `MEMBER`, defaulting to `MEMBER`)
  - On `PUT`, omitted optional fields overwrite existing values with `null` / empty collections.
- **`PatchProjectRequest`**:
  - All fields optional. Omitted fields remain unchanged.
  - Explicit `null` on `gitHubUrl` clears it to `null`; explicit `null` or `[]` on `skills`, `techStack`, or `members` clears that collection.
  - Explicit `null` or blank on required fields (`projectTitle`, `projectDescription`, `ownerId`) returns `400 Bad Request`.
- **`ProjectResponse`**:
  - Returns `projectId`, `projectTitle`, `projectDescription`, `skills`, `techStack`, `gitHubUrl`, `projectCreatedAt`, `owner` (`DeveloperSummaryResponse`: `id`, `name`, `email`), and `members` (`List<ProjectMemberResponse>`: `developerId`, `developerName`, `role`, `joinedAt`).

## Postman Collection & Verification

A Postman collection is included in `postman/collections/DevConnect API` along with a local port `8081` environment at `postman/environments/local-8081.environment.yaml`:
```powershell
postman collection run "postman/collections/DevConnect API" -e "postman/environments/local-8081.environment.yaml"
```

### Verification Performed
- **Unit & Context Tests (`.\mvnw.cmd test`)**: Verified `DevConnectApplicationTests` (Spring context + PostgreSQL) and `DeveloperAndProjectControllerTest` (MockMvc DTO contracts, `404`/`409` handling) — 4/4 tests passing.
- **End-to-End API Checks against PostgreSQL**:
  - Created developers and projects (`201 Created`) and confirmed `409 Conflict` on duplicate email/phoneNumber/project-title-per-owner and `400 Bad Request` on invalid payloads.
  - Verified `GET` by ID, unknown ID (`404 Not Found`), case-insensitive matching & non-matching skill searches (`200 OK`), and projects by developer ID across both `projectOwner` and `ProjectMember` relationships without duplicates.
  - Verified `PUT` full replacement vs `PATCH` partial updates (untouched fields preserved; explicit `null` clears nullable fields; explicit `null` on required fields rejected with `400`).
  - Verified persistence across application restarts.
