# DevConnect API - Lab 01 (Group B)

**Student:** Aryan Jaiswal (GitHub: [Aryan123go](https://github.com/Aryan123go))
**Group:** B
**My repository:** https://github.com/Aryan123go/Connect
**Instructor starter used:** https://github.com/ayushsharmasst/DevConnectGroupB

Spring Boot REST API with two modules, **Developer** and **Project**. Each endpoint works from HTTP request through DTO, service, mapper and JPA repository to PostgreSQL and back. Persistence entities are never accepted or returned at the controller boundary.

---

## 1. Tech stack

Java 17, Spring Boot (Web MVC, Data JPA, Validation), Hibernate, PostgreSQL, Maven wrapper, Postman for verification.

## 2. Project structure (group's layered structure retained)

| Package | Contents |
|---|---|
| `controller` | `DeveloperController`, `ProjectController` (HTTP in/out only), `HealthController` |
| `dto.developer` | `CreateDeveloperRequestDTO`, `UpdateDeveloperRequestDTO`, `PatchDeveloperRequestDTO`, `DeveloperResponseDTO` |
| `dto.project` | `CreateProjectRequestDTO`, `UpdateProjectRequestDTO`, `PatchProjectRequestDTO`, `ProjectResponseDTO`, `DeveloperSummaryDTO`, `ProjectMemberSummaryDTO` |
| `dto.skill` | `SkillSummaryDTO` |
| `service` / `service.Impl` | `DeveloperService(Impl)`, `ProjectService(Impl)` - business rules, ID resolution through repositories, `@Transactional` |
| `mapper` | `DeveloperMapper`, `ProjectMapper` - DTO <-> entity conversion, used only by the services |
| `repository` | `DeveloperRepository`, `ProjectRepository`, `SkillRepository` |
| `model` | `Developer`, `Project`, `ProjectMember`, `Skill`, `ProjectStatus`, `MemberRole` |
| `exception` | `ResourceNotFoundException` (404), `DuplicateResourceException` (409) |

## 3. Setup

### Prerequisites
JDK 17+, PostgreSQL, Postman, Git.

### Database
1. In pgAdmin create a database named **`devconnectb`**.
2. Copy `src/main/resources/local.properties.example` to `src/main/resources/local.properties` and put your own PostgreSQL password in it:
   ```properties
   spring.datasource.url=jdbc:postgresql://localhost:5432/devconnectb
   spring.datasource.username=postgres
   spring.datasource.password=YOUR_POSTGRES_PASSWORD
   ```
   `local.properties` is git-ignored, so no password is committed. (Alternative: set the environment variables `DB_URL`, `DB_USERNAME`, `DB_PASSWORD`.)
3. Start the app once (below). Hibernate (`ddl-auto=update`) creates the tables.
4. Run `docs/sql/seed_skills.sql` once in pgAdmin to insert the reference skills (Java, Spring Boot, PostgreSQL, React, Python, Docker -> ids 1-6).
5. Only if the `developers` table was created by an older version of this project: run `docs/sql/phase2_fix_columns.sql` (widens `bio` to 2000 characters).

### Run
```powershell
.\mvnw spring-boot:run
```
Success looks like `Started DevConnectApplication`. Check `http://localhost:8080/health`.

> Note: the generated `DevConnectApplicationTests.contextLoads` test starts the full application, so it needs the database above to be reachable. Use `.\mvnw -DskipTests package` to build without a database.

## 4. Endpoints

Base URL: `http://localhost:8080`

### Developer module - `/api/v1/developers`

| Method | URL | Purpose | Success |
|---|---|---|---|
| POST | `/api/v1/developers` | Create a developer | 201 + `Location` header |
| GET | `/api/v1/developers` | List all developers (`[]` when empty) | 200 |
| GET | `/api/v1/developers/{id}` | Get one developer | 200 / 404 |
| PUT | `/api/v1/developers/{id}` | Full update | 200 / 404 / 409 |
| PATCH | `/api/v1/developers/{id}` | Partial update | 200 / 404 / 409 |
| GET | `/api/v1/developers/search?skill=Java` | Developers having that skill (`[]` when none) | 200 |

### Project module - `/api/v1/projects`

| Method | URL | Purpose | Success |
|---|---|---|---|
| POST | `/api/v1/projects` | Create a project for an owner | 201 + `Location` header |
| GET | `/api/v1/projects` | List all projects (`[]` when empty) | 200 |
| GET | `/api/v1/projects/{id}` | Get one project | 200 / 404 |
| PUT | `/api/v1/projects/{id}` | Full update | 200 / 404 / 409 |
| PATCH | `/api/v1/projects/{id}` | Partial update | 200 / 404 / 409 |
| GET | `/api/v1/projects/search?skill=Java` | Projects whose owner or any member has the skill | 200 |
| GET | `/api/v1/projects/developer/{developerId}` | Projects a developer owns or has joined | 200 / 404 |

Also: `GET /health` (plain text) and `GET /api/v1/status` (JSON) for liveness.

### Status codes

| Code | When |
|---|---|
| 200 | Successful read / update / search (empty search returns `[]`) |
| 201 | Created |
| 400 | Request body fails the DTO rules, malformed JSON, or an invalid enum value such as `status: "FINISHED"` |
| 404 | Developer, project, owner or skill id does not exist |
| 409 | Duplicate (see rules below) |

## 5. Request / response fields

### Developer

**Create (POST) - `CreateDeveloperRequestDTO`**

| Field | Type | Rule |
|---|---|---|
| `name` | string | required, 2-100 chars |
| `email` | string | required, valid e-mail, unique (case-insensitive) |
| `phoneNumber` | string | required, 10-15 digits, optional leading `+`, unique |
| `bio` | string | required, max 2000 chars |
| `yearsOfExperience` | number | required, 0-60 |
| `city` | string | optional, max 100 |
| `githubUrl` | string | optional, max 255, unique when present |
| `linkedinUrl` | string | optional, max 255, unique when present |
| `skillIds` | number[] | optional; ids of existing skills (unknown id -> 404) |

`id`, `createdAt` and `updatedAt` are server-controlled and not accepted.

**Full update (PUT) - `UpdateDeveloperRequestDTO`**: same fields and rules as create. The client sends the complete representation: omitted optional fields (`city`, `githubUrl`, `linkedinUrl`) are **cleared**, and `skillIds` **replaces** the skill list (omitted / `[]` = no skills).

**Partial update (PATCH) - `PatchDeveloperRequestDTO`**: every field optional.
- An **omitted** field is left unchanged.
- An **explicit `null`** is treated exactly like an omitted field (unchanged), because a plain DTO cannot tell "missing" from "null".
- To clear an optional text field (`city`, `githubUrl`, `linkedinUrl`) send an empty string `""`.
- `skillIds`: omitted/`null` = unchanged, `[]` = remove all skills, `[1,2]` = replace with those skills.
- Required fields (`name`, `email`, `phoneNumber`, `bio`, `yearsOfExperience`) can be changed but never cleared (blank -> 400).

**Response - `DeveloperResponseDTO`** (single object and list items)

`id`, `name`, `email`, `phoneNumber`, `bio`, `city`, `yearsOfExperience`, `githubUrl`, `linkedinUrl`, `skills` (list of `{id, name, category}` sorted by name), `createdAt`, `updatedAt`. No project lists, so the JSON can never be recursive.

### Project

**Create (POST) - `CreateProjectRequestDTO`**

| Field | Type | Rule |
|---|---|---|
| `title` | string | required, 3-150 chars |
| `description` | string | required, max 2000 chars |
| `status` | enum | optional; `OPEN` (default), `IN_PROGRESS`, `COMPLETED`, `CANCELLED` |
| `ownerId` | number | required; id of an existing developer (unknown -> 404) |

The owner is automatically added as a project member with role `OWNER`. `id`, timestamps and the member list are server-controlled.

**Full update (PUT) - `UpdateProjectRequestDTO`**: `title`, `description`, `status` are all required. The owner and members cannot be changed here.

**Partial update (PATCH) - `PatchProjectRequestDTO`**: `title`, `description`, `status`, all optional. Omitted or `null` = unchanged; a blank title/description -> 400 (required fields are never cleared).

**Response - `ProjectResponseDTO`**

`id`, `title`, `description`, `status`, `owner` (`{id, name, email}`), `members` (list of `{developerId, name, memberRole, joinedAt}` sorted by developer id), `createdAt`, `updatedAt`. Related records are bounded summaries, never entities.

## 6. Business rules and design choices

- **Duplicates (409), Developer:** e-mail (case-insensitive), phone number, GitHub URL and LinkedIn URL must each be unique. A developer never conflicts with themselves on update.
- **Duplicates (409), Project:** one owner cannot have two projects with the same title (case-insensitive). A project never conflicts with itself on update.
- **Relationships are resolved through repositories** before assignment (skills by `findAllById`, owner by `findById`).
- **Skill search (developers):** JPQL `JOIN d.skills`, case-insensitive exact skill name, `DISTINCT`.
- **Skill search (projects):** a project has no skills of its own, so it matches when its **owner or any member** has the skill (JPQL over owner/members/skills, `DISTINCT`).
- **Projects by developer:** projects the developer owns **or** has joined (`DISTINCT`, because the owner also has a membership row). Unknown developer -> 404; developer with no projects -> `[]`.
- Mapping lives in `DeveloperMapper` / `ProjectMapper`, called only by the services; controllers only bind input and return DTOs; repositories work only with entities.
- Data is stored in PostgreSQL through JPA (no in-memory stores or hard-coded results). `spring.jpa.hibernate.ddl-auto=update` keeps data across restarts.

## 7. Postman

- Collection: `docs/postman/DevConnect-GroupB.postman_collection.json` (import into Postman; every request has assertions).
- Run the **Developers** folder first (it saves `devId` / `dev2Id`), then the **Projects** folder, in order.
- Same cases as a plain list (method, URL, body, expected result): `docs/TESTING.md`.

## 8. Checks performed

Tick each box only after you have seen it pass on your own machine with the Postman collection (or `docs/TESTING.md`):

- [ ] Application starts and `GET /health` returns 200
- [ ] Developer: create, get by id, list, PUT, PATCH (untouched fields unchanged), explicit `null` ignored, `""` clears optional field, `skillIds: []` clears skills
- [ ] Developer: skill search with a matching skill (case-insensitive, no duplicates) and a non-matching skill (`[]`)
- [ ] Developer: unknown id -> 404 (GET, PUT, PATCH); duplicate e-mail / phone -> 409 (POST, PUT, PATCH); unknown skill id -> 404; missing name -> 400
- [ ] Project: create (defaults to `OPEN`, owner added as `OWNER` member), get by id, list, PUT, PATCH (untouched fields unchanged), explicit `null` ignored
- [ ] Project: skill search (match, case-insensitive, no duplicates; non-match returns `[]`)
- [ ] Project: projects by developer (200), unknown developer (404)
- [ ] Project: unknown id -> 404 (GET, PUT, PATCH); unknown owner -> 404; duplicate title for same owner -> 409 (POST and PATCH); PUT with own unchanged title -> 200; invalid status / missing title -> 400
- [ ] Rows visible in pgAdmin (`developers`, `developer_skills`, `projects`, `project_members`)
- [ ] After stopping and restarting the app, the same records are still returned
- [ ] Response JSON contains only DTO fields (no `ownedProjects` / `enrolledProjects` / recursive structures)

## 9. Limitations / incomplete work

- Authentication, pagination and a global exception handler are out of scope for this lab and are not implemented. 404 / 409 come from `@ResponseStatus` exceptions, and 400 comes from Spring's default validation handling.
- There is no Skill controller: skills are reference data inserted with `docs/sql/seed_skills.sql` and referenced by id.
- Project membership beyond the owner (joining / leaving a project) has no endpoint in this lab, so only the owner membership is created by the API.
- No automated unit tests were added beyond the generated `contextLoads` test; verification is done with the Postman collection.
