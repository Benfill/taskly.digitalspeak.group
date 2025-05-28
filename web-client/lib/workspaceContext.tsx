"use client";

import { createContext, useContext, useState, useEffect, type ReactNode } from "react";
import { api } from "./api";
import { Workspace } from "@/types/Workspace";

// Define the shape of the workspaceentication context
interface WorkspaceContextType {
  workspace: Workspace | null;
  isLoading: boolean;
  changeWorkspace: () => Promise<void>;
}

// Create context with default values
const WorkspaceContext = createContext<WorkspaceContextType>({
  workspace: null,
  isLoading: true,
  changeWorkspace: async () => {},
});

// Workspace provider component
export function WorkspaceProvider({ children }: { children: ReactNode }) {
  const [workspace, setWorkspace] = useState<Workspace | null>(null);
  const [isLoading, setIsLoading] = useState(true);

  // Check if workspace isnt null on mount
  useEffect(() => {
    const checkWorkspace = async () => {
      try {
        const currentWorkspace = await api.getWorkspace();
        setWorkspace(currentWorkspace);
      } catch (error) {
        console.error("Workspaceentication check failed:", error);
        setWorkspace(null);
      } finally {
        setIsLoading(false);
      }
    };

    checkWorkspace();
  }, []);


  // Logout function
  const logout = async () => {
    try {
      // api.logout() tells backend to clear the cookie
      await api.logout();
      setWorkspace(null); // Clear workspace state on successful logout
    } catch (error) {
      console.error("Logout error:", error);
      // Even if logout fails on the backend, we often clear the client-side workspace state
      // to avoid inconsistencies, but logging the error is important.
      setWorkspace(null);
    } finally {
      setIsLoading(false)
    }
  };

  const workspaceContextValue: WorkspaceContextType = {
    workspace,
    isLoading,
    isWorkspaceNull: !!workspace,
    login,
    logout,
    register
  };

  return (
    <WorkspaceContext.Provider value={workspaceContextValue}>
      {children}
    </WorkspaceContext.Provider>
  );
}

// Custom hook to use workspace context
export const useWorkspace = () => {
  const context = useContext(WorkspaceContext);
  if (context === undefined) {
    throw new Error('useWorkspace must be used within an WorkspaceProvider');
  }
  return context;
};