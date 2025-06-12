"use client";

import { createContext, useContext, useState, useEffect, type ReactNode } from "react";
import { api } from "./api"; // Assuming 'api' is the module containing your API calls
import { Space } from "@/types/Space"; // Assuming you have a types/Space.ts file for the Space interface
import { Workspace } from "@/types/Workspace"; // Assuming Workspace is also defined

// Define the shape of the Space context
interface SpaceContextType {
  // Current space state
  currentSpace: Space | null;
  spaces: Space[];
  isLoading: boolean;
  isSpaceModalOpen: boolean;
  error: string | null;

  // Space management functions
  setCurrentSpace: (space: Space | null) => void;
  changeSpace: (spaceId: string) => Promise<void>;
  refreshSpaces: (workspaceId: string) => Promise<void>;
  refreshCurrentSpace: () => Promise<void>;
  toggleSpaceModal: () => void;

  // Space CRUD operations
  createSpace: (data: Partial<Space>) => Promise<Space>;
  updateSpace: (id: string, data: Partial<Space>) => Promise<Space>;
  deleteSpace: (id: string) => Promise<void>;

  // Helper functions
  isCurrentSpace: (spaceId: string) => boolean;
  hasSpaceAccess: (spaceId: string) => boolean;
}

// Create context with default values
const SpaceContext = createContext<SpaceContextType | undefined>(undefined);

// Space provider component
export function SpaceProvider({
  children,
  workspaceId,
}: {
  children: ReactNode;
  workspaceId?: string; // The ID of the currently active workspace
}) {
  const [currentSpace, setCurrentSpace] = useState<Space | null>(null);
  const [spaces, setSpaces] = useState<Space[]>([]);
  const [isLoading, setIsLoading] = useState(true);
  const [isSpaceModalOpen, setIsSpaceModalOpen] = useState(false);
  const [error, setError] = useState<string | null>(null);

  // Initialize spaces on mount or when workspaceId changes
  useEffect(() => {
      console.log("SpaceProvider - useEffect triggered for workspaceId:", workspaceId); // Add this
    if (workspaceId) {
      initializeSpaces(workspaceId);
    } else {
      setSpaces([]);
      setCurrentSpace(null);
      setIsLoading(false);
    }
  }, [workspaceId]);

  // Initialize spaces and set current space
  const initializeSpaces = async (currentWorkspaceId: string) => {
    try {
      setIsLoading(true);
      setError(null);

      // Get all spaces for the current workspace
      const workspaceSpaces = await api.getSpaces(currentWorkspaceId);
      // --- ADD THIS CONSOLE LOG ---
    console.log("API returned for workspace ID:", currentWorkspaceId, ":", workspaceSpaces);
    // ---------------------------
      setSpaces(workspaceSpaces);

      // Set the first space as current if none is selected
      // You might want to store the last selected space in localStorage
      const savedSpaceId = localStorage.getItem(`currentSpaceId_ws_${currentWorkspaceId}`);
      let initialSpace: Space | null = null;

      if (savedSpaceId && workspaceSpaces.length > 0) {
        initialSpace = workspaceSpaces.find((s) => s.id === savedSpaceId) || workspaceSpaces[0];
      } else if (workspaceSpaces.length > 0) {
        initialSpace = workspaceSpaces[0];
      }

      setCurrentSpace(initialSpace);
      if (initialSpace) {
        localStorage.setItem(`currentSpaceId_ws_${currentWorkspaceId}`, initialSpace.id);
      }
    } catch (error) {
      console.error("Failed to initialize spaces:", error);
      setError("Failed to load spaces");
      setCurrentSpace(null);
      setSpaces([]);
    } finally {
      setIsLoading(false);
    }
  };

  // Change current space
  const changeSpace = async (spaceId: string) => {
    if (!workspaceId) {
      setError("No workspace selected.");
      return;
    }
    try {
      setIsLoading(true);
      setError(null);

      // Find space in current list
      let space = spaces.find((s) => s.id === spaceId);

      // If not found in current list, fetch it
      if (!space) {
        space = await api.getSpace(spaceId);
      }

      setCurrentSpace(space);
      localStorage.setItem(`currentSpaceId_ws_${workspaceId}`, spaceId);
    } catch (error) {
      console.error("Failed to change space:", error);
      setError("Failed to change space");
    } finally {
      setIsLoading(false);
    }
  };

  // Refresh all spaces for the current workspace
  const refreshSpaces = async (currentWorkspaceId: string) => {
    try {
      setError(null);
      const workspaceSpaces = await api.getSpaces(currentWorkspaceId);
      setSpaces(workspaceSpaces);

      // Update current space if it exists in the new list
      if (currentSpace) {
        const updatedCurrentSpace = workspaceSpaces.find((s) => s.id === currentSpace.id);
        if (updatedCurrentSpace) {
          setCurrentSpace(updatedCurrentSpace);
        } else {
          // Current space no longer accessible, set to first available or null
          const newCurrent = workspaceSpaces.length > 0 ? workspaceSpaces[0] : null;
          setCurrentSpace(newCurrent);
          if (newCurrent) {
            localStorage.setItem(`currentSpaceId_ws_${currentWorkspaceId}`, newCurrent.id);
          } else {
            localStorage.removeItem(`currentSpaceId_ws_${currentWorkspaceId}`);
          }
        }
      }
    } catch (error) {
      console.error("Failed to refresh spaces:", error);
      setError("Failed to refresh spaces");
    }
  };

  // Refresh current space details
  const refreshCurrentSpace = async () => {
    if (!currentSpace) return;

    try {
      setError(null);
      const updatedSpace = await api.getSpace(currentSpace.id);
      setCurrentSpace(updatedSpace);

      // Also update in spaces list
      setSpaces((prev) => prev.map((s) => (s.id === updatedSpace.id ? updatedSpace : s)));
    } catch (error) {
      console.error("Failed to refresh current space:", error);
      setError("Failed to refresh space");
    }
  };

  // Create new space
  const createSpace = async (data: Partial<Space>): Promise<Space> => {
    try {
      setError(null);
      // Ensure the workspace relationship is included if the API expects it
      const newSpace = await api.createSpace({ ...data, workspaceId});


      refreshSpaces(workspaceId!)
      
      // Add to spaces list
      setSpaces((prev) => [...prev, newSpace]);
      
      // Set as current space
      setCurrentSpace(newSpace);
      localStorage.setItem(`currentSpaceId_ws_${workspaceId}`, newSpace.id);
      
      return newSpace;
    } catch (error) {
      console.error("Failed to create space:", error);
      setError("Failed to create space");
      throw error;
    }finally {
      setIsSpaceModalOpen(false)
    }
  };

  // Update space
  const updateSpace = async (id: string, data: Partial<Space>): Promise<Space> => {
    try {
      setError(null);
      const updatedSpace = await api.updateSpace(id, data);

      // Update in spaces list
      setSpaces((prev) => prev.map((s) => (s.id === id ? updatedSpace : s)));

      // Update current space if it's the one being updated
      if (currentSpace?.id === id) {
        setCurrentSpace(updatedSpace);
      }

      return updatedSpace;
    } catch (error) {
      console.error("Failed to update space:", error);
      setError("Failed to update space");
      throw error;
    }
  };

  // Delete space
  const deleteSpace = async (id: string): Promise<void> => {
    try {
      setError(null);
      await api.deleteSpace(id);

      // Remove from spaces list
      const updatedSpaces = spaces.filter((s) => s.id !== id);
      setSpaces(updatedSpaces);

      // If current space was deleted, switch to another one
      if (currentSpace?.id === id) {
        const newCurrent = updatedSpaces.length > 0 ? updatedSpaces[0] : null;
        setCurrentSpace(newCurrent);
        if (newCurrent && workspaceId) {
          localStorage.setItem(`currentSpaceId_ws_${workspaceId}`, newCurrent.id);
        } else if (workspaceId) {
          localStorage.removeItem(`currentSpaceId_ws_${workspaceId}`);
        }
      }
    } catch (error) {
      console.error("Failed to delete space:", error);
      setError("Failed to delete space");
      throw error;
    }
  };

  // Helper functions
  const isCurrentSpace = (spaceId: string): boolean => {
    return currentSpace?.id === spaceId;
  };

  const hasSpaceAccess = (spaceId: string): boolean => {
    return spaces.some((s) => s.id === spaceId);
  };

  function toggleSpaceModal() {
    setIsSpaceModalOpen(!isSpaceModalOpen);
  }

  const spaceContextValue: SpaceContextType = {
    currentSpace,
    spaces,
    isLoading,
    error,
    isSpaceModalOpen,
    setCurrentSpace,
    changeSpace,
    refreshSpaces,
    refreshCurrentSpace,
    createSpace,
    updateSpace,
    deleteSpace,
    isCurrentSpace,
    hasSpaceAccess,
    toggleSpaceModal,
  };

  return <SpaceContext.Provider value={spaceContextValue}>{children}</SpaceContext.Provider>;
}

// Custom hook to use space context
export const useSpace = () => {
  const context = useContext(SpaceContext);
  if (context === undefined) {
    throw new Error("useSpace must be used within a SpaceProvider");
  }
  return context;
};

// Additional hooks for specific use cases
export const useCurrentSpace = () => {
  const { currentSpace, isLoading, error } = useSpace();
  return { currentSpace, isLoading, error };
};

export const useSpaceList = () => {
  const { spaces, isLoading, error, refreshSpaces } = useSpace();
  return { spaces, isLoading, error, refreshSpaces };
};

export const useSpaceActions = () => {
  const {
    changeSpace,
    createSpace,
    updateSpace,
    deleteSpace,
    refreshSpaces,
    refreshCurrentSpace,
    toggleSpaceModal,
  } = useSpace();

  return {
    changeSpace,
    createSpace,
    updateSpace,
    deleteSpace,
    refreshSpaces,
    refreshCurrentSpace,
    toggleSpaceModal,
  };
};