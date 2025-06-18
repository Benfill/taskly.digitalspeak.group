import axios from 'axios';
import { Status } from "@/types/Status";
import { Task } from "@/types/Task";
import { Workspace, WorkspaceMember } from "@/types/Workspace";
import { Space, SpaceReq } from "@/types/Space";
import { AuthResponse, LoginPayload, RegisterPayload } from '@/types/Auth';
import { User } from '@/types/User';
import { TaskList } from '@/types/TaskList';
import { TaskTypeResp } from '@/types/TaskType';

// Base API URL
const API_BASE_URL = process.env.NEXT_PUBLIC_API_BASE_URL;

// Create an Axios instance
const axiosInstance = axios.create({
  baseURL: API_BASE_URL,
  withCredentials: true, // This is crucial for sending and receiving cookies
  headers: {
    "Content-Type": "application/json",
  },
});

// Add an interceptor for global error handling, especially for 401 Unauthorized
axiosInstance.interceptors.response.use(
  (response) => response, // If the response is successful, just return it
  (error) => {
    // Check if the error is due to an unauthorized (401) response
    if (error.response && error.response.status === 401) {
      // Redirect to login page
      window.location.href = "/login";
      // Prevent further processing of the error
      return new Promise(() => {}); // Return a never-resolving promise
    }
    // For other errors, just re-throw the error
    return Promise.reject(error);
  }
);

// Helper function for API requests
async function apiRequest<T>(endpoint: string, method = "GET", data?: any): Promise<T> {
  try {
    let response;
    switch (method.toUpperCase()) {
      case "GET":
        response = await axiosInstance.get(endpoint);
        break;
      case "POST":
        response = await axiosInstance.post(endpoint, data);
        break;
      case "PUT":
        response = await axiosInstance.put(endpoint, data);
        break;
      case "DELETE":
        response = await axiosInstance.delete(endpoint);
        break;
      default:
        throw new Error(`Unsupported HTTP method: ${method}`);
    }

    // Axios automatically parses JSON responses.
    // For 204 No Content, response.data will be undefined, which is fine.
    return response.data as T;

  } catch (error: any) {
    // The interceptor already handles 401 redirects.
    // For other errors, you can log or throw them as needed.
    console.error("API Request Error:", error);
    if (error.response && error.response.data && error.response.data.message) {
      throw new Error(error.response.data.message);
    } else {
      throw new Error(`API request failed: ${error.message || 'Unknown error'}`);
    }
  }
}

export const api = {

  // --- Authentication ---
  login: (credentials: LoginPayload) => apiRequest<AuthResponse>("/auth/login", "POST", credentials),
  register: (userData: RegisterPayload) => apiRequest<AuthResponse>("/auth/register", "POST", userData),
  logout: () => apiRequest<{ message: string }>("/auth/logout", "POST"), // Backend often responds with a message
  me: () => apiRequest<User>("/auth/me"), // Get current logged-in user's data

  // Workspaces
  getWorkspaces: () => apiRequest<Workspace[]>("/workspaces"),
  getMemberWorkspaces: () => apiRequest<Workspace[]>("/workspaces/member"),
  getWorkspace: (id: string) => apiRequest<Workspace>(`/workspaces/${id}`),
  createWorkspace: (data: Partial<Workspace>) => apiRequest<Workspace>("/workspaces", "POST", data),
  updateWorkspace: (id: string, data: Partial<Workspace>) => apiRequest<Workspace>(`/workspaces/${id}`, "PUT", data),
  deleteWorkspace: (id: string) => apiRequest(`/workspaces/${id}`, "DELETE"),


    // WorkspaceMembers
  getWorkspaceMembers: (workspaceId: string) => apiRequest<WorkspaceMember[]>(`/workspace-members/${workspaceId}`),
  getWorkspaceMember: (workspaceId: string, memberId: string) => apiRequest<WorkspaceMember>(`/workspace-members/${workspaceId}/${memberId}`),
  addMemberToWorkspace: (data: Partial<WorkspaceMember>, ) => apiRequest<WorkspaceMember>(`/${data.workspace}/user/${data.user?.id}`, "POST", data),
  removeMemberFromWorkspace: (data: Partial<WorkspaceMember>) => apiRequest(`/${data.workspace}/user/${data.user?.id}`, "DELETE"),
  updateWorkspaceMemberRole: (workspaceId: string, data: Partial<WorkspaceMember>) => apiRequest<WorkspaceMember>(`${workspaceId}/user/${data.user?.id}/role}`, "PUT", data),

  // Spaces
  getSpaces: (workspaceId: string) => apiRequest<Space[]>(`/spaces/workspace/${workspaceId}`),
  getSpace: (id: string) => apiRequest<Space>(`/spaces/${id}`),
  createSpace: (data: Partial<SpaceReq>) => apiRequest<Space>("/spaces", "POST", data),
  updateSpace: (id: string, data: Partial<Space>) => apiRequest<Space>(`/spaces/${id}`, "PUT", data),
  deleteSpace: (id: string) => apiRequest(`/spaces/${id}`, "DELETE"),

  // Tasks
  getTasks: (spaceId: string) => apiRequest<Task[]>(`/tasks/list/${spaceId}`),
  getTask: (id: string) => apiRequest<Task>(`/tasks/${id}`),
  createTask: (data: Partial<Task>) => apiRequest<Task>("/tasks", "POST", data),
  updateTask: (id: string, data: Partial<Task>) => apiRequest<Task>(`/tasks/${id}`, "PUT", data),
  deleteTask: (id: string) => apiRequest(`/tasks/${id}`, "DELETE"),

  // Task Lists
  getTaskLists: (spaceId: string) => apiRequest<TaskList[]>(`/task-lists/space/${spaceId}`),
  getTaskList: (id: string) => apiRequest<TaskList>(`/task-lists/${id}`),
  createTaskList: (data: Partial<TaskList>) => apiRequest<TaskList>("/task-lists", "POST", data),
  updateTaskList: (id: string, data: Partial<TaskList>) => apiRequest<TaskList>(`/task-lists/${id}`, "PUT", data),
  deleteTaskList: (id: string) => apiRequest(`/task-lists/${id}`, "DELETE"),

  // Users
  getUsers: () => apiRequest<User[]>("/users"),
  getUser: (id: string) => apiRequest<User>(`/users/${id}`),
  updateUser: (id: string, data: Partial<User>) => apiRequest<User>(`/users/${id}`, "PUT", data),

  // Statuses
    getStatuses: () => apiRequest<Status[]>("/statues"),

      // Types
    getTaskTypes: () => apiRequest<TaskTypeResp[]>("/task-types"),
};