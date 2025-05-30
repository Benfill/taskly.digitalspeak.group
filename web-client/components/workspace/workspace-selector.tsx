import React, { useState } from 'react';
import { Workspace } from '@/types/Workspace';
import { useWorkspace } from '@/lib/workspaceContext';

interface WorkspaceSelectorProps {
  className?: string;
  showCreateButton?: boolean;
  onWorkspaceCreate?: () => void;
}

export const WorkspaceSelector: React.FC<WorkspaceSelectorProps> = ({
  className = '',
  showCreateButton = true,
  onWorkspaceCreate
}) => {
  const {
    currentWorkspace,
    workspaces,
    isLoading,
    error,
    changeWorkspace,
    isWorkspaceModalOpen
  } = useWorkspace();
  
  const [isOpen, setIsOpen] = useState(false);
  const [isChanging, setIsChanging] = useState(false);

  const handleWorkspaceChange = async (workspace: Workspace) => {
    if (workspace.id === currentWorkspace?.id) {
      setIsOpen(false);
      return;
    }

    try {
      setIsChanging(true);
      await changeWorkspace(workspace.id);
      setIsOpen(false);
    } catch (error) {
      console.error('Failed to change workspace:', error);
    } finally {
      setIsChanging(false);
    }
  };

  const getWorkspaceInitials = (name: string) => {
    return name
      .split(' ')
      .map(word => word.charAt(0).toUpperCase())
      .join('')
      .substring(0, 2);
  };

  if (isLoading) {
    return (
      <div className={`flex items-center space-x-2 ${className}`}>
        <div className="w-8 h-8 bg-gray-200 rounded animate-pulse"></div>
        <div className="w-24 h-4 bg-gray-200 rounded animate-pulse"></div>
      </div>
    );
  }

  if (error) {
    return (
      <div className={`text-red-500 text-sm ${className}`}>
        Error loading workspaces
      </div>
    );
  }

  if (!currentWorkspace) {
    return (
      <div className={`text-gray-500 text-sm ${className}`}>
        No workspace selected
      </div>
    );
  }

  return (
    <div className={`relative ${className}`}>
      <button
        onClick={() => setIsOpen(!isOpen)}
        disabled={isChanging}
        className="flex items-center space-x-2 p-2 rounded-lg hover:bg-gray-100 transition-colors w-full text-left"
      >
        <div
          className="w-8 h-8 rounded flex items-center justify-center text-white text-sm font-medium"
          style={{ backgroundColor: currentWorkspace.color || '#6366f1' }}
        >
          {currentWorkspace.avatar ? (
            <img
              src={currentWorkspace.avatar}
              alt={currentWorkspace.name}
              className="w-full h-full rounded object-cover"
            />
          ) : (
            getWorkspaceInitials(currentWorkspace.name)
          )}
        </div>
        <div className="flex-1 min-w-0">
          <div className="font-medium text-gray-900 truncate">
            {currentWorkspace.name}
          </div>
          <div className="text-xs text-gray-500">
            {workspaces.length} workspace{workspaces.length !== 1 ? 's' : ''}
          </div>
        </div>
        <svg
          className={`w-4 h-4 text-gray-400 transition-transform ${
            isOpen ? 'rotate-180' : ''
          }`}
          fill="none"
          stroke="currentColor"
          viewBox="0 0 24 24"
        >
          <path
            strokeLinecap="round"
            strokeLinejoin="round"
            strokeWidth={2}
            d="M19 9l-7 7-7-7"
          />
        </svg>
      </button>

      {isOpen && (
        <>
          <div
            className="fixed inset-0 z-10"
            onClick={() => setIsOpen(false)}
          />
          <div className="absolute top-full left-0 right-0 mt-1 bg-white border border-gray-200 rounded-lg shadow-lg z-20 py-2">
            <div className="px-3 py-2 text-xs font-medium text-gray-500 uppercase tracking-wide">
              Your Workspaces
            </div>
            
            {workspaces.map((workspace) => (
              <button
                key={workspace.id}
                onClick={() => handleWorkspaceChange(workspace)}
                disabled={isChanging}
                className={`w-full flex items-center space-x-2 px-3 py-2 text-left hover:bg-gray-50 transition-colors ${
                  workspace.id === currentWorkspace.id ? 'bg-blue-50' : ''
                }`}
              >
                <div
                  className="w-6 h-6 rounded flex items-center justify-center text-white text-xs font-medium"
                  style={{ backgroundColor: workspace.color || '#6366f1' }}
                >
                  {workspace.avatar ? (
                    <img
                      src={workspace.avatar}
                      alt={workspace.name}
                      className="w-full h-full rounded object-cover"
                    />
                  ) : (
                    getWorkspaceInitials(workspace.name)
                  )}
                </div>
                <div className="flex-1 min-w-0">
                  <div className="font-medium text-gray-900 truncate">
                    {workspace.name}
                  </div>
                  {workspace.description && (
                    <div className="text-xs text-gray-500 truncate">
                      {workspace.description}
                    </div>
                  )}
                </div>
                {workspace.id === currentWorkspace.id && (
                  <svg
                    className="w-4 h-4 text-blue-500"
                    fill="currentColor"
                    viewBox="0 0 20 20"
                  >
                    <path
                      fillRule="evenodd"
                      d="M16.707 5.293a1 1 0 010 1.414l-8 8a1 1 0 01-1.414 0l-4-4a1 1 0 011.414-1.414L8 12.586l7.293-7.293a1 1 0 011.414 0z"
                      clipRule="evenodd"
                    />
                  </svg>
                )}
              </button>
            ))}
            
            {showCreateButton && (
              <>
                <div className="border-t border-gray-200 my-2" />
                <button
                  onClick={() => {
                    setIsOpen(false);
                    onWorkspaceCreate?.();
                  }}
                  className="w-full flex items-center space-x-2 px-3 py-2 text-left hover:bg-gray-50 transition-colors text-blue-600"
                >
                  <div className="w-6 h-6 rounded border-2 border-dashed border-blue-300 flex items-center justify-center">
                    <svg className="w-3 h-3" fill="currentColor" viewBox="0 0 20 20">
                      <path
                        fillRule="evenodd"
                        d="M10 3a1 1 0 011 1v5h5a1 1 0 110 2h-5v5a1 1 0 11-2 0v-5H4a1 1 0 110-2h5V4a1 1 0 011-1z"
                        clipRule="evenodd"
                      />
                    </svg>
                  </div>
                  <span className="font-medium">Create Workspace</span>
                </button>
              </>
            )}
          </div>
        </>
      )}
    </div>
  );
};