# DevConnect API — Spring Boot Lab 01

Group A | Original starter: `ayushsharmasst/DevConnect-2`

The Developer and Project modules use request/response DTOs, service-layer mapping, Spring Data JPA repositories and the original entity relationships. No authentication, pagination or extra business endpoints are added.

## Run locally

Requirements: JDK 17 or newer, internet access for the first Maven build. The Maven wrapper is included. Run commands from the project directory (the directory containing `pom.xml`).

### Option 1 — H2 (no PostgreSQL installation required)

```bash
chmod +x mvnw
./mvnw spring-boot:run -Dspring-boot.run.profiles=local
```

The `local` profile uses a file-based H2 database at `data/devconnect.mv.db`; its data is retained across restarts. The profile initializes three sample skills (Java, Spring Boot, Python). On a fresh database their IDs are 1, 2 and 3. Do not delete `data/` between persistence checks. The directory is ignored by Git.

### Option 2 — original PostgreSQL configuration

Create an empty `devconnecta` database and a user with schema creation privileges. Set credentials in your shell, not in source files:

```bash
export DB_URL=jdbc:postgresql://localhost:5432/devconnecta
export DB_USERNAME=devconnect_a
export DB_PASSWORD='your-local-password'
./mvnw spring-boot:run
```

Hibernate creates/updates the schema. To prepare sample skills after startup, run `src/main/resources/skills.sql` in your PostgreSQL client. Obtain their actual IDs with `SELECT skill_id, name FROM skills ORDER BY skill_id;`. Update the collection variables if necessary. PostgreSQL remains the default profile.

The API runs at `http://localhost:8080`. GET `/health` is the starter health endpoint.

## Endpoints

| Method | Path | Success |
| --- | --- | --- |
| POST | `/api/v1/developers` | 201 |
| GET | `/api/v1/developers` | 200 |
| GET | `/api/v1/developers/{id}` | 200 |
| PUT | `/api/v1/developers/{id}` | 200 |
| PATCH | `/api/v1/developers/{id}` | 200 |
| GET | `/api/v1/developers/search?skill=Java` | 200 |
| POST | `/api/v1/projects` | 201 |
| GET | `/api/v1/projects` | 200 |
| GET | `/api/v1/projects/{id}` | 200 |
| PUT | `/api/v1/projects/{id}` | 200 |
| PATCH | `/api/v1/projects/{id}` | 200 |
| GET | `/api/v1/projects/search?skill=Java` | 200 |
| GET | `/api/v1/projects/developers/{id}` | 200 |

Unknown record, owner or skill IDs return 404. Empty lists/search results return 200 with `[]`; an unknown developer on the projects-by-developer route returns 404. Skill matching is case-insensitive and exact, and results are distinct. Duplicate developer email or phone returns 409 (including updates that would collide with another developer). The model has no unique constraint on project titles. Invalid required fields return 400.

## DTO contracts

Developer POST and PUT share a complete request contract:

```json
{
  "name": "Alice Kumar",
  "email": "alice@example.com",
  "phoneNumber": "+919876543210",
  "bio": "Backend developer",
  "githubUrl": "https://github.com/alice",
  "linkedInUrl": "https://www.linkedin.com/in/alice",
  "yearsOfExperience": 2.0,
  "skillIds": [1, 2]
}
```

Required: `name`, `email`, `phoneNumber`, `bio`, `yearsOfExperience`. URLs and `skillIds` are optional. The response has `id`, `name`, `email`, `phoneNumber`, `bio`, `githubUrl`, `linkedinUrl` (original response spelling), `yearsOfExperience`, `skillIds`, `skills` (names), `activeProjectCount` (owned project count), `createdAt`, and `updatedAt`.

Project POST and PUT share a complete request contract:

```json
{
  "projectTitle": "DevConnect",
  "description": "Developer collaboration API",
  "ownerId": 1,
  "githubUrl": "https://github.com/alice/devconnect",
  "techStackIds": [1, 2]
}
```

Required: `projectTitle`, `description`, `ownerId` (an existing developer). Optional: `githubUrl`, `techStackIds`. Response fields: `id`, `projectTitle`, `description`, `ownerId`, `githubUrl`, `techStackIds`, `techStack` (names), `createdAt`. IDs and timestamps are server controlled. Skills and owners are resolved through repositories; duplicate IDs in a skill list are deduplicated. The projects-by-developer query matches both owner and existing ProjectMember records. Membership editing is not part of the requested lab endpoints; existing memberships are retained when a project is updated.

### PUT and PATCH

- PUT replaces all writable fields; missing optional URLs become null and missing skill lists become empty. Required fields must be included.
- PATCH has a separate request DTO. Only non-null fields are changed; omitted fields and explicit JSON null are both treated as unchanged. An empty `skillIds` or `techStackIds` array explicitly clears that list. To clear optional URLs, use PUT with null or omit them from the full request.
- Neither operation replaces the generated ID or creation timestamp. Developer `updatedAt` is server-controlled. List responses use the same response DTO as single records, without nested entities.

## Verification

```bash
./mvnw test
```

The integration test uses an isolated in-memory H2 database and exercises both services, JPA skill queries, owner/member project lookup, replacement, partial updates and fresh database reads.

Import `DevConnect.postman_collection.json` into Postman. Start the app using either profile. Run the collection in order on a fresh database (or use the matching skill IDs for your existing database). The first request generates unique developer contact details and stores the returned ID. The collection also checks missing IDs, duplicates, matching/nonmatching skills, DTO fields and PATCH preservation. Restart the application and repeat the final two GET requests to verify persisted data survives a restart.

**Verification status:** Source code and the assignment checklist were reviewed. All Java source files passed Java 17 syntax parsing; the POM XML and Postman JSON parsed successfully. Maven execution was attempted but could not download Maven Central dependencies in the preparation environment, so compilation, test execution, HTTP checks and restart persistence have not yet been verified. Run the above checks before submission. PostgreSQL-specific behavior has not been tested.

## Submission

Push this project to your own GitHub repository (not the instructor's starter). Make it accessible to your instructor, confirm the latest commit includes the README and request collection, and submit the repository link through the assignment form.
