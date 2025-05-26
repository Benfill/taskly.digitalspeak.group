import { User } from "./User";

// Define the expected types for auth operations (adjust based on your backend)
export interface LoginPayload {
  email: string;
  password: string;
}

export interface RegisterPayload {
  username: string; // Or name, adjust as per your backend
  email: string;
  password: string;
}

// Assuming your backend returns a User object on successful login/registration
// For logout, it might return an empty object or a success message
export interface AuthResponse {
  user: User;
  message?: string; // Optional message from backend
}