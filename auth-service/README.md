# Taskly auth service

Separate Spring Boot application that stores accounts, checks passwords and issues JSON Web Tokens for Taskly. The [API](../api/README.md) calls it over HTTP. For the project overview and setup, see the [main README](../README.md).

## Requirements

- Java 17 or later and Maven
- PostgreSQL. It uses the same `tasklydb` database as the API.

## Configuration

Copy `.env.example` to `.env`. The example values are for Docker Compose. To run without Docker, use `localhost` in `DB_URL`.

| Variable | Purpose |
| --- | --- |
| `PORT` | HTTP port, `8081` by default |
| `DB_URL`, `DB_USERNAME`, `DB_PASSWORD` | Database connection |
| `JWT_SIGNING_KEY` | Base64 key of at least 32 bytes, from `openssl rand -base64 32` |
| `JWT_TOKEN_VALIDITY` | Token lifetime in milliseconds, 24 hours by default |
| `ADMIN_EMAIL`, `ADMIN_PASSWORD` | Optional. First administrator, created at startup when both are set |

```bash
mvn spring-boot:run
```

## Endpoints

| Method and path | Purpose |
| --- | --- |
| `POST /api/auth/register` | Create an account |
| `POST /api/auth/login` | Check the credentials and return a token |
| `GET /api/auth/me` | Return the user of the token |
| `GET /api/auth/validate-token` | Check a token, used by the API on each request |

The last two expect `Authorization: Bearer <token>`.

`/api/applications` has code to manage client applications and their API keys, but it is not usable yet: requests with a valid admin token get a 403 response.

## Security

- Passwords are hashed with BCrypt.
- Tokens are signed with HS256.
- Password reset is not implemented, and tokens are not refreshed.
- No default account exists. Set `ADMIN_EMAIL` and `ADMIN_PASSWORD` to create the first administrator.
- Tokens of disabled accounts are refused.
- The global roles (`ROLE_ADMIN`, `ROLE_DEVELOPER`, `ROLE_MEMBER`, `ROLE_VIEWER`) are not used by the API, which has its own [workspace roles](../README.md#workspace-roles).

## Tests

`mvn test` runs 4 tests: 3 for authentication and 1 that checks that the application starts. They use an H2 database in memory, so no database server is needed.
