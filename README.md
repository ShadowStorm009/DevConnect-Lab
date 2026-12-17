# DevConnect Lab 01

## Group

Group A

## Setup

1. Use Java 17.
2. Create a PostgreSQL database named `devconnecta`.
3. Set `DB_USERNAME` and `DB_PASSWORD` for the database user. Optionally set `DB_URL` (default: `jdbc:postgresql://localhost:5432/devconnecta`).
4. Run:
   ```bash
   ./mvnw spring-boot:run
   ```

The application listens on `http://localhost:8080`.

## Endpoints

| Method | Endpoint | Purpose |
|---|---|---|
| GET | `/api/v1/developers` | List developers |
| GET | `/api/v1/developers/{id}` | Retrieve a developer |
| GET | `/api/v1/developers/search?skill={skill}` | Search developers by skill |
| POST | `/api/v1/developers` | Create a developer |
| PUT | `/api/v1/developers/{id}` | Fully replace permitted developer fields |
| PATCH | `/api/v1/developers/{id}` | Partially update a developer |
| GET | `/api/v1/projects` | List projects |
| GET | `/api/v1/projects/{id}` | Retrieve a project |
| GET | `/api/v1/projects/search?skill={skill}` | Search projects by tech-stack skill |
| GET | `/api/v1/projects/developers/{id}` | List projects owned or joined by a developer |
| POST | `/api/v1/projects` | Create a project |
| PUT | `/api/v1/projects/{id}` | Fully replace permitted project fields |
| PATCH | `/api/v1/projects/{id}` | Partially update a project |

## Developer fields

Create and full-update request fields: `name`, `email`, `phoneNumber`, `bio`, `githubUrl`, `linkedInUrl`, `yearsOfExperience`, and `skills`.

PATCH changes only non-null supplied fields. Explicit JSON `null` values leave the field unchanged. An empty `skills` array removes all skill associations.

Response fields: `id`, `name`, `email`, `phoneNumber`, `bio`, `yearsOfExperience`, `githubUrl`, `linkedinUrl`, `skills`, `activeProjectCount`, `createdAt`, and `updatedAt`.

## Project fields

Create and full-update request fields: `projectTitle`, `description`, `ownerId`, `githubUrl`, and `techStack`.
`title` is accepted as an alias for `projectTitle`.

PATCH changes only non-null supplied fields. Explicit JSON `null` values leave the field unchanged. An empty `techStack` array removes all tech-stack associations.

Response fields: `id`, `projectTitle`, `description`, `ownerId`, `ownerName`, `githubUrl`, `techStack`, and `createdAt`.

## Verification

- Start PostgreSQL and verify the application context starts.
- POST and GET a developer.
- GET the developer list.
- PUT and PATCH the developer; verify omitted PATCH fields remain unchanged.
- Search matching and nonmatching skills.
- POST and GET a project.
- PUT and PATCH the project.
- GET projects by developer ID.
- Verify unknown IDs return 404 and duplicate email/phone/project conflicts return 409.

No work is intentionally left incomplete.
