"use client";

import { User } from "@/types/User"; // Ensure this path is correct for your User type

import { LoginPayload, RegisterPayload, AuthResponse } from "@/types/Auth";


import { createContext, useContext, useState, useEffect, type ReactNode } from "react";
import { api } from "./api";

// Define the shape of the authentication context
interface AuthContextType {
  user: User | null;
  isLoading: boolean;
  isAuthenticated: boolean;
  // Use LoginPayload type directly for the login function's argument
  login: (credentials: LoginPayload) => Promise<void>;
  logout: () => Promise<void>;
  // Use RegisterPayload type directly for the register function's argument
  register: (userData: RegisterPayload) => Promise<void>;
}

// Create context with default values
const AuthContext = createContext<AuthContextType>({
  user: null,
  isLoading: true,
  isAuthenticated: false,
  login: async () => {},
  logout: async () => {},
  register: async () => {},
});

// Auth provider component
export function AuthProvider({ children }: { children: ReactNode }) {
  const [user, setUser] = useState<User | null>(null);
  const [isLoading, setIsLoading] = useState(true);

  // Check if user is authenticated on mount
  useEffect(() => {
    const checkAuth = async () => {
      try {
        // api.me() will automatically send the cookie and handle 401 redirects
        const currentUser = await api.me();
        setUser(currentUser);
      } catch (error) {
        // If api.me() throws an error (e.g., network error, or non-401 API error),
        // it means the user is not authenticated or there was a problem.
        // The 401 redirect is handled by the Axios interceptor in api.ts
        console.error("Authentication check failed:", error);
        setUser(null);
      } finally {
        setIsLoading(false);
      }
    };

    checkAuth();
  }, []);

  // Login function
  // Now directly accepts LoginPayload
  const login = async (credentials: LoginPayload) => {
    setIsLoading(true);
    try {
      // api.login() sends the credentials and your backend sets the cookie
      const authResponse: AuthResponse = await api.login(credentials);
      setUser(authResponse.user); // Assuming authResponse has a 'user' property
    } catch (error) {
      console.error("Login error:", error);
      setUser(null); // Ensure user is null on login failure
      throw error; // Re-throw the error for the component to handle
    } finally {
      setIsLoading(false);
    }
  };

  // Logout function
  const logout = async () => {
    try {
      // api.logout() tells backend to clear the cookie
      await api.logout();
      setUser(null); // Clear user state on successful logout
    } catch (error) {
      console.error("Logout error:", error);
      // Even if logout fails on the backend, we often clear the client-side user state
      // to avoid inconsistencies, but logging the error is important.
      setUser(null);
    } finally {
      setIsLoading(false)
    }
  };

  // Register function
  // Now directly accepts RegisterPayload
  const register = async (userData: RegisterPayload) => {
    setIsLoading(true);
    try {
      // api.register() sends user data and backend registers, then sets cookie
      const authResponse: AuthResponse = await api.register(userData);
      setUser(authResponse.user); // Assuming authResponse has a 'user' property
    } catch (error) {
      console.error("Registration error:", error);
      setUser(null); // Ensure user is null on registration failure
      throw error;
    } finally {
      setIsLoading(false);
    }
  };

  const authContextValue: AuthContextType = {
    user,
    isLoading,
    isAuthenticated: !!user, // Simple boolean check if user object exists
    login,
    logout,
    register
  };

  return (
    <AuthContext.Provider value={authContextValue}>
      {children}
    </AuthContext.Provider>
  );
}

// Custom hook to use auth context
export const useAuth = () => {
  const context = useContext(AuthContext);
  if (context === undefined) {
    throw new Error('useAuth must be used within an AuthProvider');
  }
  return context;
};