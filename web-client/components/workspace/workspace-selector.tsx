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
      <div className={`flex items-center space-x-3 p-2 ${className}`}>
        <div className="w-7 h-7 bg-gray-200 rounded animate-pulse"></div>
        <div className="flex flex-col space-y-1">
          <div className="w-20 h-3 bg-gray-200 rounded animate-pulse"></div>
          <div className="w-16 h-2 bg-gray-200 rounded animate-pulse"></div>
        </div>
      </div>
    );
  }

  if (error) {
    return (
      <div className={`text-red-500 text-sm p-2 ${className}`}>
        Error loading workspaces
      </div>
    );
  }

  if (!currentWorkspace) {
    return (
      <div className={`text-gray-500 text-sm p-2 ${className}`}>
        No workspace selected
      </div>
    );
  }

  return (
    <div className={`relative ${className}`}>
      <button
        onClick={() => setIsOpen(!isOpen)}
        disabled={isChanging}
        className="group flex items-center space-x-3 p-2 rounded-md hover:bg-gray-50 transition-all duration-150 w-full text-left border border-transparent hover:border-gray-200"
      >
        <div
          className="w-7 h-7 rounded-md flex items-center justify-center text-white text-xs font-semibold shadow-sm"
          style={{ backgroundColor: currentWorkspace.color || '#7b68ee' }}
        >
          {currentWorkspace.avatar ? (
            <img
              src={currentWorkspace.avatar}
              alt={currentWorkspace.name}
              className="w-full h-full rounded-md object-cover"
            />
          ) : (
            getWorkspaceInitials(currentWorkspace.name)
          )}
        </div>
        <div className="flex-1 min-w-0">
          <div className="font-semibold hover:text-gray-800 text-gray-500 text-sm truncate leading-tight">
            {currentWorkspace.name}
          </div>
          <div className="text-xs text-gray-500 leading-tight">
            {workspaces.length} workspace{workspaces.length !== 1 ? 's' : ''}
          </div>
        </div>
        <svg
          className={`w-4 h-4 text-gray-400 transition-transform duration-200 group-hover:text-gray-600 ${
            isOpen ? 'rotate-180' : ''
          }`}
          fill="none"
          stroke="currentColor"
          viewBox="0 0 24 24"
          strokeWidth={2}
        >
          <path
            strokeLinecap="round"
            strokeLinejoin="round"
            d="M19 9l-7 7-7-7"
          />
        </svg>
      </button>

      {isOpen && (
        <>
          <div
            className="fixed inset-0 z-40"
            onClick={() => setIsOpen(false)}
          />
          <div className="absolute top-full left-0 right-0 mt-2 bg-white border border-gray-200 rounded-lg shadow-xl z-50 py-1 min-w-[280px]">
            <div className="px-4 py-3 border-b border-gray-100">
              <div className="text-xs font-semibold text-gray-400 uppercase tracking-wider">
                Workspaces
              </div>
            </div>
            
            <div className="py-1">
              {workspaces.map((workspace) => (
                <button
                  key={workspace.id}
                  onClick={() => handleWorkspaceChange(workspace)}
                  disabled={isChanging}
                  className={`w-full flex items-center space-x-3 px-4 py-2.5 text-left hover:bg-gray-50 transition-colors duration-150 ${
                    workspace.id === currentWorkspace.id ? 'bg-blue-50 border-r-2 border-blue-500' : ''
                  }`}
                >
                  <div
                    className="w-7 h-7 rounded-md flex items-center justify-center text-white text-xs font-semibold shadow-sm flex-shrink-0"
                    style={{ backgroundColor: workspace.color || '#7b68ee' }}
                  >
                    {workspace.avatar ? (
                      <img
                        src={workspace.avatar}
                        alt={workspace.name}
                        className="w-full h-full rounded-md object-cover"
                      />
                    ) : (
                      getWorkspaceInitials(workspace.name)
                    )}
                  </div>
                  <div className="flex-1 min-w-0">
                    <div className="font-semibold text-gray-800 text-sm truncate leading-tight">
                      {workspace.name}
                    </div>
                    {workspace.description && (
                      <div className="text-xs text-gray-500 truncate leading-tight mt-0.5">
                        {workspace.description}
                      </div>
                    )}
                  </div>
                  {workspace.id === currentWorkspace.id && (
                    <svg
                      className="w-4 h-4 text-blue-500 flex-shrink-0"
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
            </div>
            
            {showCreateButton && (
              <>
                <div className="border-t border-gray-100 my-1" />
                <button
                  onClick={() => {
                    setIsOpen(false);
                    onWorkspaceCreate?.();
                  }}
                  className="w-full flex items-center space-x-3 px-4 py-2.5 text-left hover:bg-gray-50 transition-colors duration-150 text-purple-600 hover:text-purple-700"
                >
                  <div className="w-7 h-7 rounded-md border-2 border-dashed border-purple-300 flex items-center justify-center bg-purple-50 flex-shrink-0">
                    <svg className="w-3.5 h-3.5" fill="currentColor" viewBox="0 0 20 20">
                      <path
                        fillRule="evenodd"
                        d="M10 3a1 1 0 011 1v5h5a1 1 0 110 2h-5v5a1 1 0 11-2 0v-5H4a1 1 0 110-2h5V4a1 1 0 011-1z"
                        clipRule="evenodd"
                      />
                    </svg>
                  </div>
                  <span className="font-semibold text-sm">Create workspace</span>
                </button>
              </>
            )}
          </div>
        </>
      )}
    </div>
  );
};