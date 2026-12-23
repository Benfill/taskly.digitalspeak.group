# Taskly

Taskly is a project and task management application inspired by ClickUp. I built it during my final-year internship at [Digital Speak Group](https://digitalspeakgroup.com), between April and June 2025.

It has three parts: a Spring Boot API, a separate Spring Boot authentication service, and a Next.js web client.

> **Project status: in progress, not production ready.**
> The API and the authentication service run and work together. The web client is only partly connected to them: some pages show sample data, and the admin pages are empty files. There is no public demo.

## What works today

| Area | API | Web client |
| --- | --- | --- |
| Register, log in, log out, current user | Yes | Yes |
| Workspaces | Create, read, update, delete, search | List and create |
| Workspace members and roles | List, add, remove, change role | No |
| Spaces | Create, read, update, delete, search | Navigation, overview and create |
| Folders and task lists | Create, read, update, delete | Navigation only |
| Tasks | Create, read, update, delete, assign, tag, change status, filter by date, search | Creation form only, see [Known limits](#known-limits) |
| Statuses, task types and tags | Create, read, update, delete | No management screen |

### Planned, not implemented

Entities and some service interfaces exist for the items below, but they have **no API endpoint and no working screen**:

- Comments and notifications
- Time tracking
- Custom fields
- Saved views, such as board or calendar
- Reports

### Web pages that use sample data

| Page | State |
| --- | --- |
| `/login`, `/register` | Connected to the API |
| `/spaces/[spaceId]` | Space details come from the API. Its tasks do not load, because the page asks for them with the wrong identifier. |
| `/dashboard` | Statistics and recent activity are written in the code |
| `/spaces/[spaceId]/task-lists/[taskListId]` | Tasks and users are written in the code |
| `/adminDashboard`, `/users`, `/roles`, `/workspaces` | Empty files, they return an error |

## Architecture

```mermaid
flowchart LR
    Browser["Web client<br/>Next.js, port 3000"] -->|"HTTP, jwt cookie"| API["API<br/>Spring Boot, port 8080"]
    API -->|"login, register, validate token"| Auth["Auth service<br/>Spring Boot, port 8081"]
    API --> DB[("PostgreSQL<br/>tasklydb")]
    Auth --> DB
```

- **API** (`api/`): workspaces, spaces, folders, task lists and tasks. Layers: controller, service, repository, with DTOs and MapStruct mappers.
- **Auth service** (`auth-service/`): owns passwords and tokens. It is a separate application that the API calls over HTTP.
- **Web client** (`web-client/`): Next.js App Router. It only talks to the API.
- Both services use the same database and share the `users` table.

Data is organised as Workspace > Space > Folder > Task list > Task.

Diagrams: [class diagram](./Docs/taskly_class_diagram.png) and [use case diagram](./Docs/taskly_use_case.png). They show the full design, including the planned parts.

### Authentication

1. The client sends the email and password to `POST /api/auth/login` on the API.
2. The API forwards them to the auth service, which checks the BCrypt password hash and returns a JWT signed with HS256, valid for 24 hours by default.
3. The API stores the token in a `jwt` cookie marked `HttpOnly` and `Secure`.
4. On each request the API reads the token from the cookie, or from an `Authorization: Bearer` header, and asks the auth service to validate it.

The API keeps no session. It accepts cross-origin requests from `http://localhost:3000` only.

### Workspace roles

The roles are `OWNER`, `ADMIN`, `DEVELOPPER` (spelled this way in the code), `MEMBER` and `GUEST`. The person who creates a workspace becomes its owner.

| Action | Who can do it |
| --- | --- |
| Read a workspace and its content | Every member |
| Create, update and delete folders, task lists, tasks, tags and statuses | Every member except `GUEST` |
| Update the workspace, manage its spaces and members | `OWNER`, `ADMIN` |
| Appoint, change or remove an `ADMIN` | `OWNER` |
| Delete the workspace | `OWNER` |

Members can leave a workspace. The owner cannot be removed, and their role cannot be changed. `DEVELOPPER` and `MEMBER` have the same rights for now.

## Tech stack

- **Backend:** Java 17, Spring Boot 3.3, Spring Security, Spring Data JPA, MapStruct, Maven
- **Database:** PostgreSQL
- **Frontend:** Next.js 15, React 19, TypeScript, Tailwind CSS, Axios
- **Tooling:** Docker Compose for the two services and the database

## Getting started

You need Java 17 or later, Node.js 18.18 or later, and either Docker or a local PostgreSQL and Maven.

```bash
git clone https://github.com/Benfill/taskly.digitalspeak.group.git
cd taskly.digitalspeak.group
cp api/.env.example api/.env
cp auth-service/.env.example auth-service/.env
```

Run `openssl rand -base64 32` and put the result in `JWT_SIGNING_KEY` in **both** `.env` files. The `.env` files are ignored by Git and must stay that way.

### Option 1: Docker Compose

```bash
docker compose up --build
```

This starts PostgreSQL, the auth service and the API. The web client is not included, so start it as shown below.

### Option 2: run the services locally

1. Create a PostgreSQL database named `tasklydb`.
2. In both `.env` files, set `DB_URL=jdbc:postgresql://localhost:5432/tasklydb` and your database user and password.
3. In `api/.env`, set `AUTH_SERVICE_URL=http://localhost:8081`.
4. Start the auth service first, because the API calls it:

   ```bash
   cd auth-service
   mvn spring-boot:run
   ```

5. Then, in a second terminal:

   ```bash
   cd api
   mvn spring-boot:run
   ```

### Web client

```bash
cd web-client
echo "NEXT_PUBLIC_API_BASE_URL=http://localhost:8080/api" > .env.local
npm install --legacy-peer-deps
npm run dev
```

Open <http://localhost:3000> and create an account on the register page.

To start with an administrator and a sample workspace, set `ADMIN_EMAIL` and `ADMIN_PASSWORD` in `auth-service/.env`, and the same `ADMIN_EMAIL` in `api/.env`, before the first start. Without them, no account and no sample data are created.

## Known limits

- `npm run build` fails in the web client because the admin pages are empty. Use `npm run dev`.
- The web client calls addresses that the API does not have: the lists of statuses and task types. The task creation form depends on them, so its choices stay empty.
- The automated tests cover workspace permissions and login (26 tests in the API, 4 in the auth service). They run on an in-memory database. The web client has no tests.

## Documentation

- [API](./api/README.md)
- [Auth service](./auth-service/README.md)
- [Web client](./web-client/README.md)

## Author

[Anass Benfillous](https://github.com/Benfill): API, authentication service, web client and diagrams, as an intern at Digital Speak Group.

No licence has been chosen for this repository.
