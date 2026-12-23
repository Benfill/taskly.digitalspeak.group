# Taskly API

Main backend of Taskly: workspaces, spaces, folders, task lists and tasks. For the project overview and setup, see the [main README](../README.md).

## Requirements

- Java 17 or later and Maven
- PostgreSQL
- The [auth service](../auth-service/README.md), started first

## Configuration

Copy `.env.example` to `.env`. The example values are for Docker Compose. To run without Docker, change the two addresses:

| Variable | Purpose | Local value |
| --- | --- | --- |
| `DB_URL` | Database address | `jdbc:postgresql://localhost:5432/tasklydb` |
| `DB_USERNAME`, `DB_PASSWORD` | Database account | Yours |
| `AUTH_SERVICE_URL` | Address of the auth service | `http://localhost:8081` |
| `JWT_SIGNING_KEY` | Same value as in the auth service | Output of `openssl rand -base64 32` |
| `HIBERNATE_DDL_AUTO` | Schema handling | `update` |

```bash
mvn spring-boot:run
```

| `ADMIN_EMAIL` | Optional. Account that receives the sample data | Same value as in the auth service |

The API listens on <http://localhost:8080>. If `ADMIN_EMAIL` is set and that account exists, a first start adds a sample workspace, space, folder and list.

## Endpoints

Everything except login and register needs a valid token, sent in the `jwt` cookie or as `Authorization: Bearer <token>`. Request bodies are defined in `dto/request`. Identifiers are UUIDs.

| Resource | Endpoints |
| --- | --- |
| `/api/auth` | `POST /login`, `POST /register`, `POST /logout`, `GET /me` |
| `/api/workspaces` | `POST`, `GET`, `GET /{id}`, `PUT /{id}`, `DELETE /{id}`, `GET /member`, `GET /owner/{id}`, `GET /search` |
| `/api/workspace-members/workspace/{workspaceId}` | `GET`, `POST /user/{userId}`, `DELETE /user/{userId}`, `PUT /user/{userId}/role`, `GET /user/{userId}/is-admin` |
| `/api/spaces` | `POST`, `GET /{id}`, `PUT /{id}`, `DELETE /{id}`, `GET /workspace/{id}`, `GET /search/space/{id}`, `PUT /assign/statuses` |
| `/api/folders` | `POST`, `GET /{id}`, `PUT /{id}`, `DELETE /{id}`, `GET /Folder/{id}`, `GET /space/{id}/{name}` |
| `/api/task-lists` | `POST`, `GET /{id}`, `PUT /{id}`, `DELETE /{id}`, `GET /Folder/{id}`, `GET /space/{id}` |
| `/api/tasks` | `POST`, `GET /{id}`, `PUT /{id}`, `DELETE /{id}`, `GET /list/{id}`, `GET /search/{query}`, `GET /filter/date`, `PUT /status/{id}`, `PUT /assign/{id}/{userId}`, `PUT /unassign/{id}/{userId}`, `PUT /tag/{id}/{tagId}`, `PUT /assign/type` |
| `/api/tags` | `POST`, `GET /{id}`, `PUT /{id}`, `DELETE /{id}`, `GET /space/{spaceId}`, `GET /search` |
| `/api/statuses`, `/api/task-types` | `POST`, `GET /{id}`, `PUT /{id}`, `DELETE /{id}` |

Comments, notifications, time tracking, custom fields, views and reports have no endpoint yet.

## Access control

The API checks the workspace role of the caller on every workspace, member, space, folder, list, task, tag and status, and refuses requests that mix resources from two workspaces. Task types are shared, and only their creator can change them. See [Workspace roles](../README.md#workspace-roles).

## Code layout

```text
src/main/java/group/digitalspeak/taskly/
├── config/        Application configuration
├── controller/    REST controllers
├── dto/           Request and response objects
├── exception/     Exceptions and error handling
├── mapper/        Entity and DTO mapping
├── model/         JPA entities and enums
├── repository/    Spring Data repositories
├── security/      Token filter and security rules
├── seeder/        Sample data for development
├── service/       Business logic
└── vallidation/   Workspace role checks
```

## Tests

`mvn test` runs 26 tests: 25 for workspace permissions and 1 that checks that the application starts. They use an H2 database in memory, so no database server is needed.
