// Base API URL
const API_BASE_URL = "/api"

// Helper function for API requests
async function apiRequest<T>(endpoint: string, method = "GET", data?: any): Promise<T> {
  const url = `${API_BASE_URL}${endpoint}`

  const options: RequestInit = {
    method,
    headers: {
      "Content-Type": "application/json",
    },
    credentials: "include", // Important for cookies
  }

  if (data && method !== "GET") {
    options.body = JSON.stringify(data)
  }

  const response = await fetch(url, options)

  if (!response.ok) {
    // Handle 401 Unauthorized - redirect to login
    if (response.status === 401) {
      window.location.href = "/login"
      throw new Error("Authentication required")
    }

    // Handle other errors
    const errorData = await response.json().catch(() => ({}))
    throw new Error(errorData.message || `API request failed with status ${response.status}`)
  }

  // For 204 No Content
  if (response.status === 204) {
    return {} as T
  }

  return await response.json()
}

// Types
export interface Space {
  id: string
  name: string
  color: string
  isPrivate: boolean
  teamId: string
}

export interface Team {
  id: string
  name: string
  color: string
  spaces: Space[]
}

export type TaskPriority = "URGENT" | "HIGH" | "NORMAL" | "LOW"
export type TaskStatus = "TO_DO" | "IN_PROGRESS" | "COMPLETE" | "CANCELED"

export interface Task {
  id: string
  name: string
  description?: string
  status: TaskStatus
  priority: TaskPriority
  assigneeId?: string
  dueDate?: string
  spaceId: string
  parentTaskId?: string
  tags?: string[]
  timeEstimate?: number
  timeSpent?: number
}

export interface User {
  id: string
  email: string
  fullName: string
  role: "ADMIN" | "MEMBER" | "GUEST"
  profilePicture?: string
}

// API functions
export const api = {
  // Teams
  getTeams: () => apiRequest<Team[]>("/teams"),
  getTeam: (id: string) => apiRequest<Team>(`/teams/${id}`),
  createTeam: (data: Omit<Team, "id" | "spaces">) => apiRequest<Team>("/teams", "POST", data),
  updateTeam: (id: string, data: Partial<Team>) => apiRequest<Team>(`/teams/${id}`, "PUT", data),
  deleteTeam: (id: string) => apiRequest(`/teams/${id}`, "DELETE"),

  // Spaces
  getSpaces: (teamId: string) => apiRequest<Space[]>(`/teams/${teamId}/spaces`),
  getSpace: (id: string) => apiRequest<Space>(`/spaces/${id}`),
  createSpace: (data: Omit<Space, "id">) => apiRequest<Space>("/spaces", "POST", data),
  updateSpace: (id: string, data: Partial<Space>) => apiRequest<Space>(`/spaces/${id}`, "PUT", data),
  deleteSpace: (id: string) => apiRequest(`/spaces/${id}`, "DELETE"),

  // Tasks
  getTasks: (spaceId: string) => apiRequest<Task[]>(`/spaces/${spaceId}/tasks`),
  getTask: (id: string) => apiRequest<Task>(`/tasks/${id}`),
  createTask: (data: Omit<Task, "id">) => apiRequest<Task>("/tasks", "POST", data),
  updateTask: (id: string, data: Partial<Task>) => apiRequest<Task>(`/tasks/${id}`, "PUT", data),
  deleteTask: (id: string) => apiRequest(`/tasks/${id}`, "DELETE"),

  // Users
  getUsers: () => apiRequest<User[]>("/users"),
  getUser: (id: string) => apiRequest<User>(`/users/${id}`),
  updateUser: (id: string, data: Partial<User>) => apiRequest<User>(`/users/${id}`, "PUT", data),
}
