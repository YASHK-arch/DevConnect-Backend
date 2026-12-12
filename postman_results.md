# DevConnect API Verification Results

**Date:** 2026-12-12  
**Client:** Postman CLI 1.97.2  
**Environment:** `Local 8081` (`http://localhost:8081`)  
**Database configuration:** PostgreSQL (`devconnectc`), Hibernate `ddl-auto=update`

## Collection run

Ran the `DevConnect API` Postman collection against the local service.

| Metric | Result |
|---|---:|
| Requests executed | 15 |
| Post-response tests | 15 |
| Failed requests / tests | 0 |
| Total run duration | 523 ms |
| Average response time | 14 ms |

The collection covered health/status, developer and project create/list/retrieve, skill search, full replacement, partial update, and projects-by-developer.

## Additional API checks

Ran 20 further Postman CLI requests with expected HTTP status assertions and response-content checks. Developer `id=3` and project `id=3` were used for the focused CRUD cases.

| Module | Check | Result |
|---|---|---|
| Developers | Create (201), retrieve by ID (200), and list (200) | PASS |
| Developers | Full `PUT` replacement (200) | PASS |
| Developers | Partial `PATCH` (200); updated bio/city while name, email, phone, skills, and experience remained unchanged | PASS |
| Developers | Matching skill search (200) includes the record; nonmatching skill search (200) returns an empty list | PASS |
| Developers | Duplicate email conflict (409) | PASS |
| Developers | Unknown developer ID (404) | PASS |
| Projects | Create (201), retrieve by ID (200), and list (200) | PASS |
| Projects | Full `PUT` replacement (200) | PASS |
| Projects | Partial `PATCH` (200); description changed while title, owner, member role, skills, and tech stack remained unchanged | PASS |
| Projects | Matching skill search (200) includes the record; nonmatching skill search (200) returns an empty list | PASS |
| Projects | Projects-by-developer (200) includes the created project | PASS |
| Projects | Unknown project ID and projects for unknown developer (404) | PASS |
| Projects | Duplicate title for the same owner (409) | PASS |
| Projects | Duplicate member developer IDs (409) | PASS |

## Response JSON / DTO contract

Compared response object keys against the response DTO shape and checked nested project relationship objects. No unexpected fields or recursive entity relationships were present.

- **Developer:** `id`, `name`, `email`, `phoneNumber`, `bio`, `city`, `skills`, `linkedInUrl`, `githubUrl`, `yearsOfExperience`, `ownedProjectIds`, `joinedProjectIds`, `createdAt`, `updatedAt`
- **Project:** `projectId`, `projectTitle`, `projectDescription`, `skills`, `techStack`, `gitHubUrl`, `projectCreatedAt`, `owner`, `members`
- **Project owner summary:** `id`, `name`, `email`
- **Project member summary:** `developerId`, `developerName`, `role`, `joinedAt`

## Persistence across application restart

**Not verified.** Before restart, the API was serving requests. The confirmed DevConnect Java process was stopped, then two debug-launch attempts were made (the second after the user requested a retry). Postman CLI received `ECONNREFUSED` after both attempts. There is currently no listener on port 8081, no DevConnect Java process, and no active debug session. The launcher shell does not contain `DB_PASSWORD`, while `application.properties` requires it for the PostgreSQL datasource (`${DB_PASSWORD}`); this is a likely startup blocker.

The earlier successful writes and reads confirm that the active application handled the records, but they do **not** establish that the changes survived an application restart. The application is currently stopped. Make `DB_PASSWORD` available to the Java launch process (do not put the value in this report or chat), then rerun the launch and read-back checks before treating database persistence as passed.
