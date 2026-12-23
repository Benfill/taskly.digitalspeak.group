# Taskly web client

Next.js interface for Taskly. It is in progress: part of it is connected to the API and part of it shows sample data. For the project overview, see the [main README](../README.md).

## Requirements

- Node.js 18.18 or later
- The [auth service](../auth-service/README.md) on port 8081 and the [API](../api/README.md) on port 8080

## Setup

Create `.env.local`. The address must end with `/api`:

```env
NEXT_PUBLIC_API_BASE_URL=http://localhost:8080/api
```

```bash
npm install --legacy-peer-deps
npm run dev
```

Open <http://localhost:3000>. The API accepts requests from this address only.

## State of each page

| Page | State |
| --- | --- |
| `/login`, `/register` | Connected to the API |
| `/spaces/[spaceId]` | Space details come from the API. Its tasks do not load, because the page asks for them with the wrong identifier. |
| Sidebar, workspace and space forms | Connected to the API |
| Task creation form | Partly connected. It asks for lists of statuses and task types that the API does not provide, so these choices stay empty. |
| `/dashboard` | Sample data in the code |
| `/spaces/[spaceId]/task-lists/[taskListId]` | Sample data in the code |
| `/adminDashboard`, `/users`, `/roles`, `/workspaces` | Empty files, they return an error |

`middleware.ts` sends visitors without a `jwt` cookie to the login page. It checks that the cookie exists, and the API checks that the token is valid.

## Scripts

| Command | Purpose |
| --- | --- |
| `npm run dev` | Development server |
| `npm run build` | Production build. It fails for now because the admin pages are empty. |
| `npm start` | Serve a finished build |
| `npm run lint` | Next.js lint command. ESLint is not configured yet, so it opens the setup question. |

There are no automated tests yet.

## Code layout

```text
app/          Pages, grouped by (auth), (dashboard) and (adminDashboard)
components/   Layout, workspace, space, task and base UI components
hooks/        Shared React hooks
lib/          API client and React contexts
types/        TypeScript types
middleware.ts Redirects between public and private pages
```

Built with Next.js 15, React 19, TypeScript, Tailwind CSS and Axios.
