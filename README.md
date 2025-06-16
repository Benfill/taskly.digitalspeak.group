# 🧠 Taskly - A Task Management Platform

Taskly is an advanced project and task management platform developed as part of an internship at [Digital Speak Group](https://digitalspeakgroup.com). Inspired by tools like ClickUp, Taskly empowers teams to collaborate, manage workspaces, create tasks, and track progress — all in a modular and scalable architecture.

## 🏗️ Project Architecture

- **Backend:** Spring Boot (Java 17)
- **Frontend:** Next.js (WIP)
- **Authentication:** Custom Spring Boot-based Auth Service (integrated via Maven dependency/JAR)
- **Database:** PostgreSQL (recommended)
- **Security:** JWT authentication, role-based access control
- **Modular:** Clean package structure with DTOs, mappers, services, repositories

---

## 📦 Features

### ✅ Core Modules
- 🛠 **Create & Manage Tasks**
- 🗂 **Spaces, Views & Folders**
- 🧩 **Custom Fields & Tags**
- 🧑‍🤝‍🧑 **Team & Member Roles**
- 🔐 **Secure Auth with Custom Auth Module**
- 🔁 **Task Progress Tracking**
- 💬 **Comments & Notifications**
- ⏱ **Time Tracking**

### 🛡️ Roles & Permissions
| Role   | Access Level |
|--------|--------------|
| Admin  | Full control: manage users, roles, tasks, settings |
| Member | Can collaborate, create tasks, and track work |
| Guest  | Limited access to public spaces/tasks |

---

## 📂 Folder Structure (Backend)

```plaintext
src/
└── main/
    └── java/group/digitalspeak/taskly/
        ├── configs/
        ├── controller/
        ├── dto/
        ├── exception/
        ├── mapper/
        ├── model/
        │   └── entity/
        │       ├── enums/
        │       └── *.java (Entities)
        ├── repository/
        ├── security/service/
        ├── service/
        ├── validation/
        └── TasklyApplication.java
```

---

## 🧱 Entity Overview

Key Entities include:

- `User`, `Team`, `Workspace`, `WorkspaceMember`
- `Task`, `Comment`, `Status`, `Notification`
- `TimeTracking`, `Tag`, `CustomField`, `Folder`, `View`, `List`

See [Class Diagram](./Docs/taskly_class_diagram.png) for details.

---

## 🧑‍💻 Use Case Diagram

Taskly supports a wide range of use cases such as:

- Task creation, assignment, and customization
- Space and role configuration
- Progress tracking and notifications

See [Use Case Diagram](./Docs/taskly_use_case.png)

---

## 🔐 Custom Auth Service

A standalone authentication and authorization service is provided as a separate **Spring Boot module** and integrated into Taskly via:

- Maven dependency or direct JAR import
- JWT-based stateless authentication
- Token validation filters and role-checks
- Secure endpoints with granular access control

This ensures modularity, reusability, and centralized user management across future services.
You can test it with [Auth Tester](./test-auth-integration.sh).

---

## 🚀 Getting Started

### Prerequisites
- Java 17+
- Maven 3.8+
- PostgreSQL
- Node.js (for frontend)

### Setup (Backend)

```bash
# Clone the repository
git clone https://github.com/Benfill/taskly-digitalspeak-group.git
cd taskly-digitalspeak-group

# Run backend
cd api
./mvnw spring-boot:run
```

> Make sure to configure database connection in `application.yml`.

---

## 🧑‍🎓 About the Developer

Hi! I'm **Anass Benfillous**, an intern at Digital Speak Group. During this internship, I handled the development of Taskly, including:

- Full Spring Boot API structure
- Independent Auth microservice
- Diagrams (UML, use case, class)
- RESTful endpoints and layered architecture
- Nextjs For frontend

The frontend will be developed using **Next.js** and integrated soon.

---

## 📃 License

MIT License © 2025 Digital Speak Group / Anass Benfillous
