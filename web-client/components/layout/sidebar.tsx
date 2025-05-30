"use client"

import { useEffect, useState } from "react"
import Link from "next/link"
import { usePathname } from "next/navigation"
import { 
  ChevronDown, 
  ChevronRight, 
  Plus, 
  Settings, 
  Users, 
  Inbox, 
  Calendar, 
  Clock, 
  BarChart2, 
  Home,
  Folder as FolderIcon,
  List
} from "lucide-react"
import { cn } from "@/lib/utils"

import { Button } from "@/components/ui/button"
import { Space } from "@/types/Space"
import { WorkspaceSelector } from "../workspace/workspace-selector"
import { api } from "@/lib/api"
import { useWorkspace } from "@/lib/workspaceContext"
import Loader from "../loader"
import { TaskList } from "@/types/TaskList"
import { Folder } from "@/types/Folder"

export function Sidebar() {
  const pathname = usePathname()
  const [spaces, setSpaces] = useState<Space[]>([])
  const [expandedSpaces, setExpandedSpaces] = useState<Record<string, boolean>>({})
  const [expandedFolders, setExpandedFolders] = useState<Record<string, boolean>>({})
  const { currentWorkspace, isLoading, toggleWorkspaceModal } = useWorkspace()
  const [loading, setLoading] = useState(false)

  useEffect(() => {
    if (!currentWorkspace?.id) return
    
    setLoading(true)
    const fetchData = async () => {
      try {
        const spacesResp = await api.getSpaces(currentWorkspace.id)
        setSpaces(spacesResp)
      } catch (error) {
        console.error("Error fetching sidebar data:", error)
      } finally {
        setLoading(false)
      }
    }
    
    fetchData()
  }, [currentWorkspace])

  const toggleSpace = (spaceId: string) => {
    setExpandedSpaces((prev) => ({
      ...prev,
      [spaceId]: !prev[spaceId],
    }))
  }

  const toggleFolder = (folderId: string) => {
    setExpandedFolders((prev) => ({
      ...prev,
      [folderId]: !prev[folderId],
    }))
  }

  // Get root folders (folders without parent)
  const getRootFolders = (space: Space): Folder[] => {
    return space.folders?.filter((folder: { parentId: any; isHidden: any }) => !folder.parentId && !folder.isHidden) || []
  }

  // Get subfolders of a specific folder
  const getSubfolders = (space: Space, parentId: string): Folder[] => {
    return space.folders?.filter((folder: { parentId: string; isHidden: any }) => folder.parentId === parentId && !folder.isHidden) || []
  }

  // Get task lists that belong directly to a space (not in any folder)
  const getSpaceTaskLists = (space: Space): TaskList[] => {
    return space.lists?.filter((list: { folderId: any }) => !list.folderId) || []
  }

  // Get task lists that belong to a specific folder
  const getFolderTaskLists = (space: Space, folderId: string): TaskList[] => {
    return space.lists?.filter((list: { folderId: string }) => list.folderId === folderId) || []
  }

  // Recursive function to render folders and their contents
  const renderFolder = (space: Space, folder: Folder, depth: number = 0) => {
    const subfolders = getSubfolders(space, folder.id)
    const taskLists = getFolderTaskLists(space, folder.id)
    const hasContent = subfolders.length > 0 || taskLists.length > 0
    const isExpanded = expandedFolders[folder.id]

    return (
      <div key={folder.id} style={{ marginLeft: `${depth * 16}px` }}>
        {/* Folder Header */}
        <button
          onClick={() => toggleFolder(folder.id)}
          className="w-full flex items-center justify-between px-3 py-2 text-sm rounded-md hover:bg-gray-100"
        >
          <div className="flex items-center gap-2">
            <FolderIcon size={14} className="text-gray-500" />
            <span>{folder.name}</span>
          </div>
          {hasContent && (
            isExpanded ? <ChevronDown size={12} /> : <ChevronRight size={12} />
          )}
        </button>
        
        {/* Folder Content */}
        {isExpanded && hasContent && (
          <div className="ml-4 mt-1 space-y-1">
            {/* Render task lists in this folder */}
            {taskLists.map((taskList) => (
              <Link
                key={taskList.id}
                href={`/spaces/${space.id}/task-lists/${taskList.id}`}
                className={cn(
                  "flex items-center gap-2 px-3 py-2 text-sm rounded-md",
                  pathname === `/spaces/${space.id}/task-lists/${taskList.id}` 
                    ? "bg-primary/10 text-primary" 
                    : "hover:bg-gray-100"
                )}
              >
                <List size={12} className="text-gray-500" />
                <span>{taskList.name}</span>
              </Link>
            ))}
            
            {/* Render subfolders recursively */}
            {subfolders.map((subfolder) => 
              renderFolder(space, subfolder, depth + 1)
            )}
            
            {/* Add Task List to Folder */}
            <button className="w-full flex items-center gap-2 px-3 py-2 text-xs text-gray-500 hover:bg-gray-100 rounded-md">
              <Plus size={12} />
              <span>Add List</span>
            </button>
          </div>
        )}
      </div>
    )
  }

  if (isLoading || loading) {
    return (
      <div className="h-screen w-64 bg-gray-50 border-r flex items-center justify-center">
        <Loader />
      </div>
    )
  }

  return (
    <div className="h-screen w-64 bg-gray-50 border-r flex flex-col">
      <div className="p-4 border-b">
        <WorkspaceSelector onWorkspaceCreate={toggleWorkspaceModal} />
      </div>

      <div className="flex-1 overflow-auto p-2">
        {/* Navigation Links */}
        <div className="space-y-1">
          <Link
            href="/dashboard"
            className={cn(
              "flex items-center gap-2 px-3 py-2 rounded-md text-sm font-medium",
              pathname === "/dashboard" ? "bg-primary/10 text-primary" : "hover:bg-gray-100",
            )}
          >
            <Home size={18} />
            <span>Home</span>
          </Link>

          <Link
            href="/inbox"
            className={cn(
              "flex items-center gap-2 px-3 py-2 rounded-md text-sm font-medium",
              pathname === "/inbox" ? "bg-primary/10 text-primary" : "hover:bg-gray-100",
            )}
          >
            <Inbox size={18} />
            <span>Inbox</span>
          </Link>

          <Link
            href="/calendar"
            className={cn(
              "flex items-center gap-2 px-3 py-2 rounded-md text-sm font-medium",
              pathname === "/calendar" ? "bg-primary/10 text-primary" : "hover:bg-gray-100",
            )}
          >
            <Calendar size={18} />
            <span>Calendar</span>
          </Link>

          <Link
            href="/time-tracking"
            className={cn(
              "flex items-center gap-2 px-3 py-2 rounded-md text-sm font-medium",
              pathname === "/time-tracking" ? "bg-primary/10 text-primary" : "hover:bg-gray-100",
            )}
          >
            <Clock size={18} />
            <span>Time Tracking</span>
          </Link>

          <Link
            href="/reports"
            className={cn(
              "flex items-center gap-2 px-3 py-2 rounded-md text-sm font-medium",
              pathname === "/reports" ? "bg-primary/10 text-primary" : "hover:bg-gray-100",
            )}
          >
            <BarChart2 size={18} />
            <span>Reports</span>
          </Link>
        </div>

        {/* Spaces Section */}
        <div className="mt-6">
          <div className="flex items-center justify-between px-3 py-2">
            <h3 className="text-sm font-semibold text-gray-500">SPACES</h3>
            <Button variant="ghost" size="icon" className="h-5 w-5">
              <Plus size={14} />
            </Button>
          </div>

          <div className="mt-1 space-y-1">
            {spaces.map((space) => (
              <div key={space.id}>
                {/* Space Header */}
                <button
                  onClick={() => toggleSpace(space.id)}
                  className="w-full flex items-center justify-between px-3 py-2 text-sm font-medium rounded-md hover:bg-gray-100"
                >
                  <div className="flex items-center gap-2">
                    <div className="w-3 h-3 rounded-sm" style={{ backgroundColor: space.color }} />
                    <span>{space.name}</span>
                  </div>
                  {expandedSpaces[space.id] ? <ChevronDown size={16} /> : <ChevronRight size={16} />}
                </button>

                {/* Space Content */}
                {expandedSpaces[space.id] && (
                  <div className="ml-4 mt-1 space-y-1">
                    {/* Space Overview Link */}
                    <Link
                      href={`/spaces/${space.id}`}
                      className={cn(
                        "flex items-center gap-2 px-3 py-2 text-sm rounded-md",
                        pathname === `/spaces/${space.id}` ? "bg-primary/10 text-primary" : "hover:bg-gray-100",
                      )}
                    >
                      <div className="w-2 h-2 rounded-sm" style={{ backgroundColor: space.color }} />
                      <span>Overview</span>
                    </Link>

                    {/* Direct task lists (not in folders) */}
                    {getSpaceTaskLists(space).map((taskList) => (
                      <Link
                        key={taskList.id}
                        href={`/spaces/${space.id}/task-lists/${taskList.id}`}
                        className={cn(
                          "flex items-center gap-2 px-3 py-2 text-sm rounded-md",
                          pathname === `/spaces/${space.id}/task-lists/${taskList.id}` 
                            ? "bg-primary/10 text-primary" 
                            : "hover:bg-gray-100"
                        )}
                      >
                        <List size={14} className="text-gray-500" />
                        <span>{taskList.name}</span>
                      </Link>
                    ))}

                    {/* Root folders and their nested content */}
                    {getRootFolders(space).map((folder) => 
                      renderFolder(space, folder)
                    )}

                    {/* Add new Task List/Folder */}
                    <button className="w-full flex items-center gap-2 px-3 py-2 text-xs text-gray-500 hover:bg-gray-100 rounded-md">
                      <Plus size={14} />
                      <span>Add List</span>
                    </button>
                  </div>
                )}
              </div>
            ))}
          </div>
        </div>
      </div>

      {/* Footer */}
      <div className="p-4 border-t">
        <div className="flex items-center justify-between">
          <Link href="/settings" className="flex items-center gap-2 text-sm text-gray-600 hover:text-gray-900">
            <Settings size={16} />
            <span>Settings</span>
          </Link>
          <Link href="/team" className="flex items-center gap-2 text-sm text-gray-600 hover:text-gray-900">
            <Users size={16} />
            <span>Team</span>
          </Link>
        </div>
      </div>
    </div>
  )
}