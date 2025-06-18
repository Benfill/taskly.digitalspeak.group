"use client";

import { createContext, useContext, useState, useEffect, type ReactNode } from "react";
import { api } from "./api";
import { Workspace, WorkspaceMember } from "@/types/Workspace";

// Define the shape of the workspace context
interface WorkspaceContextType {
  // Current workspace state
  currentWorkspace: Workspace | null;
  currentWorkspaceId?: string;
  workspaces: Workspace[];
  isLoading: boolean;
  isWorkspaceModalOpen: boolean;
  error: string | null;
  
  // Workspace management functions
  setCurrentWorkspace: (workspace: Workspace | null) => void;
  changeWorkspace: (workspaceId: string) => Promise<void>;
  refreshWorkspaces: () => Promise<void>;
  refreshCurrentWorkspace: () => Promise<void>;
  toggleWorkspaceModal: () => void;

    // Workspace Members management functions
  getWorkspaceMembers: (workspaceId: string) => Promise<WorkspaceMember[]>;
  
  // Workspace CRUD operations
  createWorkspace: (data: Partial<Workspace>) => Promise<Workspace>;
  updateWorkspace: (id: string, data: Partial<Workspace>) => Promise<Workspace>;
  deleteWorkspace: (id: string) => Promise<void>;
  
  // Helper functions
  isCurrentWorkspace: (workspaceId: string) => boolean;
  hasWorkspaceAccess: (workspaceId: string) => boolean;
}

// Create context with default values
const WorkspaceContext = createContext<WorkspaceContextType | undefined>(undefined);

// Workspace provider component
export function WorkspaceProvider({ children }: { children: ReactNode }) {
  const [currentWorkspace, setCurrentWorkspace] = useState<Workspace | null>(null);
   const [currentWorkspaceMembers, setCurrentWorkspaceMembers] = useState<WorkspaceMember[] | null>(null);
  const [workspaces, setWorkspaces] = useState<Workspace[]>([]);
  const [isLoading, setIsLoading] = useState(true);
  const [isWorkspaceModalOpen,  setIsWorkspaceModalOpen] = useState(false);
  const [error, setError] = useState<string | null>(null);

  // Initialize workspaces on mount
  useEffect(() => {
    initializeWorkspaces();
  }, []);

  // Initialize workspaces and set current workspace
  const initializeWorkspaces = async () => {
    try {
      setIsLoading(true);
      setError(null);
      
      // Get all workspaces the user is a member of
      const memberWorkspaces = await api.getMemberWorkspaces();
      setWorkspaces(memberWorkspaces);
      
      // Set the first workspace as current if none is selected
      // You might want to store the last selected workspace in localStorage
      const savedWorkspaceId = localStorage.getItem('currentWorkspaceId');
      let initialWorkspace: Workspace | null = null;
      
      if (savedWorkspaceId && memberWorkspaces.length > 0) {
        initialWorkspace = memberWorkspaces.find(ws => ws.id === savedWorkspaceId) || memberWorkspaces[0];
      } else if (memberWorkspaces.length > 0) {
        initialWorkspace = memberWorkspaces[0];
      }
      
      setCurrentWorkspace(initialWorkspace);
      if (initialWorkspace) {
        localStorage.setItem('currentWorkspaceId', initialWorkspace.id);
      }
      
    } catch (error) {
      console.error("Failed to initialize workspaces:", error);
      setError("Failed to load workspaces");
      setCurrentWorkspace(null);
      setWorkspaces([]);
    } finally {
      setIsLoading(false);
    }
  };

  // Change current workspace
  const changeWorkspace = async (workspaceId: string) => {
    try {
      setIsLoading(true);
      setError(null);
      
      // Find workspace in current list
      let workspace = workspaces.find(ws => ws.id === workspaceId);
      
      // If not found in current list, fetch it
      if (!workspace) {
        workspace = await api.getWorkspace(workspaceId);
      }
      
      setCurrentWorkspace(workspace);
      localStorage.setItem('currentWorkspaceId', workspaceId);
      
    } catch (error) {
      console.error("Failed to change workspace:", error);
      setError("Failed to change workspace");
    } finally {
      setIsLoading(false);
    }
  };

  // Get All Workspace Members
  const getWorkspaceMembers = async (workspaceId: string): Promise<WorkspaceMember[]> => {
    try {
      setIsLoading(true);
      setError(null);
      
      const members = await api.getWorkspaceMembers(workspaceId);
      
      setCurrentWorkspaceMembers(members);
      localStorage.setItem('currentWorkspaceId', workspaceId);
      return members
    } catch (error) {
      console.error("Failed to change workspace:", error);
      setError("Failed to change workspace");
      return [];
    } finally {
      setIsLoading(false);
    }
  };

  // Refresh all workspaces
  const refreshWorkspaces = async () => {
    try {
      setError(null);
      const memberWorkspaces = await api.getMemberWorkspaces();
      setWorkspaces(memberWorkspaces);
      
      // Update current workspace if it exists in the new list
      if (currentWorkspace) {
        const updatedCurrentWorkspace = memberWorkspaces.find(ws => ws.id === currentWorkspace.id);
        if (updatedCurrentWorkspace) {
          setCurrentWorkspace(updatedCurrentWorkspace);
        } else {
          // Current workspace no longer accessible, set to first available or null
          const newCurrent = memberWorkspaces.length > 0 ? memberWorkspaces[0] : null;
          setCurrentWorkspace(newCurrent);
          if (newCurrent) {
            localStorage.setItem('currentWorkspaceId', newCurrent.id);
          } else {
            localStorage.removeItem('currentWorkspaceId');
          }
        }
      }
      
    } catch (error) {
      console.error("Failed to refresh workspaces:", error);
      setError("Failed to refresh workspaces");
    }
  };

  // Refresh current workspace details
  const refreshCurrentWorkspace = async () => {
    if (!currentWorkspace) return;
    
    try {
      setError(null);
      const updatedWorkspace = await api.getWorkspace(currentWorkspace.id);
      setCurrentWorkspace(updatedWorkspace);
      
      // Also update in workspaces list
      setWorkspaces(prev => 
        prev.map(ws => ws.id === updatedWorkspace.id ? updatedWorkspace : ws)
      );
      
    } catch (error) {
      console.error("Failed to refresh current workspace:", error);
      setError("Failed to refresh workspace");
    }
  };

  // Create new workspace
  const createWorkspace = async (data: Partial<Workspace>): Promise<Workspace> => {
    try {
      setError(null);
      const newWorkspace = await api.createWorkspace(data);
      
      // Add to workspaces list
      setWorkspaces(prev => [...prev, newWorkspace]);
      
      // Set as current workspace
      setCurrentWorkspace(newWorkspace);
      localStorage.setItem('currentWorkspaceId', newWorkspace.id);
      
      return newWorkspace;
    } catch (error) {
      console.error("Failed to create workspace:", error);
      setError("Failed to create workspace");
      throw error;
    }
  };

  // Update workspace
  const updateWorkspace = async (id: string, data: Partial<Workspace>): Promise<Workspace> => {
    try {
      setError(null);
      const updatedWorkspace = await api.updateWorkspace(id, data);
      
      // Update in workspaces list
      setWorkspaces(prev => 
        prev.map(ws => ws.id === id ? updatedWorkspace : ws)
      );
      
      // Update current workspace if it's the one being updated
      if (currentWorkspace?.id === id) {
        setCurrentWorkspace(updatedWorkspace);
      }
      
      return updatedWorkspace;
    } catch (error) {
      console.error("Failed to update workspace:", error);
      setError("Failed to update workspace");
      throw error;
    }
  };

  // Delete workspace
  const deleteWorkspace = async (id: string): Promise<void> => {
    try {
      setError(null);
      await api.deleteWorkspace(id);
      
      // Remove from workspaces list
      const updatedWorkspaces = workspaces.filter(ws => ws.id !== id);
      setWorkspaces(updatedWorkspaces);
      
      // If current workspace was deleted, switch to another one
      if (currentWorkspace?.id === id) {
        const newCurrent = updatedWorkspaces.length > 0 ? updatedWorkspaces[0] : null;
        setCurrentWorkspace(newCurrent);
        if (newCurrent) {
          localStorage.setItem('currentWorkspaceId', newCurrent.id);
        } else {
          localStorage.removeItem('currentWorkspaceId');
        }
      }
      
    } catch (error) {
      console.error("Failed to delete workspace:", error);
      setError("Failed to delete workspace");
      throw error;
    }
  };

  // Helper functions
  const isCurrentWorkspace = (workspaceId: string): boolean => {
    return currentWorkspace?.id === workspaceId;
  };

  const hasWorkspaceAccess = (workspaceId: string): boolean => {
    return workspaces.some(ws => ws.id === workspaceId);
  };

  function toggleWorkspaceModal() {
        setIsWorkspaceModalOpen(!isWorkspaceModalOpen)
    }

  const workspaceContextValue: WorkspaceContextType = {
    currentWorkspace,
    currentWorkspaceId : currentWorkspace?.id,
    workspaces,
    isLoading,
    error,
    isWorkspaceModalOpen,
    setCurrentWorkspace,
    changeWorkspace,
    refreshWorkspaces,
    refreshCurrentWorkspace,
    createWorkspace,
    updateWorkspace,
    deleteWorkspace,
    isCurrentWorkspace,
    hasWorkspaceAccess,
    toggleWorkspaceModal,
    getWorkspaceMembers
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
    throw new Error('useWorkspace must be used within a WorkspaceProvider');
  }
  return context;
};

// Additional hooks for specific use cases
export const useCurrentWorkspace = () => {
  const { currentWorkspace, isLoading, error } = useWorkspace();
  return { currentWorkspace, isLoading, error };
};

export const useWorkspaceList = () => {
  const { workspaces, isLoading, error, refreshWorkspaces } = useWorkspace();
  return { workspaces, isLoading, error, refreshWorkspaces };
};

export const useWorkspaceActions = () => {
  const {
    changeWorkspace,
    createWorkspace,
    updateWorkspace,
    deleteWorkspace,
    refreshWorkspaces,
    refreshCurrentWorkspace,
    toggleWorkspaceModal, 
    getWorkspaceMembers,
        currentWorkspaceId 
  } = useWorkspace();
  
  return {
    changeWorkspace,
    createWorkspace,
    updateWorkspace,
    deleteWorkspace,
    refreshWorkspaces,
    refreshCurrentWorkspace,
    toggleWorkspaceModal,
    getWorkspaceMembers,
        currentWorkspaceId 
  };
};