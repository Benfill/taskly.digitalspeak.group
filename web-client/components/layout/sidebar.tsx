"use client"

import { usePathname } from "next/navigation"
import Link from "next/link"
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
  List,
  MoreHorizontal,
  Star,
  Archive,
  Trash2
} from "lucide-react"
import { cn } from "@/lib/utils"

import { Button } from "@/components/ui/button"
import { WorkspaceSelector } from "../workspace/workspace-selector"
import { useWorkspace } from "@/lib/workspaceContext"
import Loader from "../loader"
import { useSpace } from "@/lib/SpaceContext"
import { useEffect, useState } from "react"
import { Folder } from "@/types/Folder"
import { TaskList } from "@/types/TaskList"

export function Sidebar() {
  const pathname = usePathname()
  const { 
    currentSpace,
    spaces,
    isLoading,
    isSpaceModalOpen,
    toggleSpaceModal,
    createSpace,
    changeSpace,
    setCurrentSpace,
  } = useSpace()
  const { currentWorkspace, toggleWorkspaceModal } = useWorkspace()
  const [expandedSpaces, setExpandedSpaces] = useState<Record<string, boolean>>({})
  const [expandedFolders, setExpandedFolders] = useState<Record<string, boolean>>({})

  // Initialize expanded spaces
  useEffect(() => {
    if (spaces.length > 0) {
      setExpandedSpaces(prev => {
        const newState = {...prev}
        spaces.forEach(space => {
          if (newState[space.id] === undefined) {
            newState[space.id] = true // Default to expanded
          }
        })
        return newState
      })
    }
  }, [spaces])

  const toggleSpace = (spaceId: string) => {
    setExpandedSpaces(prev => ({
      ...prev,
      [spaceId]: !prev[spaceId],
    }))
  }

  const toggleFolder = (folderId: string) => {
    setExpandedFolders(prev => ({
      ...prev,
      [folderId]: !prev[folderId],
    }))
  }

  // Get root folders (folders without parent)
  const getRootFolders = (spaceId: string) => {
    const space = spaces.find(s => s.id === spaceId)
    return space?.folders?.filter((folder : Folder)  => !folder.parentId && !folder.isHidden) || []
  }

  // Get subfolders of a specific folder
  const getSubfolders = (spaceId: string, parentId: string) => {
    const space = spaces.find(s => s.id === spaceId)
    return space?.folders?.filter((folder : Folder) => folder.parentId === parentId && !folder.isHidden) || []
  }

  // Get task lists that belong directly to a space (not in any folder)
  const getSpaceTaskLists = (spaceId: string) => {
    const space = spaces.find(s => s.id === spaceId)
    return space?.lists?.filter((list : TaskList) => !list.folderId) || []
  }

  // Get task lists that belong to a specific folder
  const getFolderTaskLists = (spaceId: string, folderId: string) => {
    const space = spaces.find(s => s.id === spaceId)
    return space?.lists?.filter((list : TaskList) => list.folderId === folderId) || []
  }

  // Recursive function to render folders and their contents
  const renderFolder = (spaceId: string, folder: any, depth: number = 0) => {
    const subfolders = getSubfolders(spaceId, folder.id)
    const taskLists = getFolderTaskLists(spaceId, folder.id)
    const hasContent = subfolders.length > 0 || taskLists.length > 0
    const isExpanded = expandedFolders[folder.id]

    return (
      <div key={folder.id} style={{ marginLeft: `${depth * 12}px` }}>
        {/* Folder Header */}
        <div className="group flex items-center justify-between hover:bg-gray-700 rounded-sm">
          <button
            onClick={() => toggleFolder(folder.id)}
            className="flex-1 flex items-center gap-2 px-2 py-1 text-sm text-gray-300"
          >
            {hasContent && (
              isExpanded ? <ChevronDown className="h-3 w-3" /> : <ChevronRight className="h-3 w-3" />
            )}
            <FolderIcon className="h-3 w-3 text-gray-400" />
            <span className="truncate">{folder.name}</span>
          </button>
          <Button
            variant="ghost"
            size="sm"
            className="opacity-0 group-hover:opacity-100 h-6 w-6 p-0 text-gray-400 hover:text-white"
          >
            <MoreHorizontal className="h-3 w-3" />
          </Button>
        </div>
        
        {/* Folder Content */}
        {isExpanded && hasContent && (
          <div className="ml-3 mt-1 space-y-1">
            {/* Render task lists in this folder */}
            {taskLists.map((taskList: any) => (
              <div key={taskList.id} className="group flex items-center justify-between hover:bg-gray-700 rounded-sm">
                <Link
                  href={`/spaces/${spaceId}/task-lists/${taskList.id}`}
                  className={cn(
                    "flex-1 flex items-center gap-2 px-2 py-1 text-sm rounded-sm",
                    pathname === `/spaces/${spaceId}/task-lists/${taskList.id}` 
                      ? "bg-purple-600/20 text-purple-300" 
                      : "text-gray-300"
                  )}
                >
                  <List className="h-3 w-3 text-gray-400" />
                  <span className="truncate">{taskList.name}</span>
                </Link>
                <Button
                  variant="ghost"
                  size="sm"
                  className="opacity-0 group-hover:opacity-100 h-6 w-6 p-0 text-gray-400 hover:text-white"
                >
                  <MoreHorizontal className="h-3 w-3" />
                </Button>
              </div>
            ))}
            
            {/* Render subfolders recursively */}
            {subfolders.map((subfolder: any) => 
              renderFolder(spaceId, subfolder, depth + 1)
            )}
          </div>
        )}
      </div>
    )
  }

  const handleCreateSpace = async () => {
    if (!currentWorkspace) return
    try {
      const newSpace = await createSpace({
        name: "New Space",
        color: "#6b7280",
      }, currentWorkspace)
      setExpandedSpaces(prev => ({ ...prev, [newSpace.id]: true }))
    } catch (error) {
      console.error("Failed to create space:", error)
    }
  }

  if (isLoading) {
    return (
      <div className="h-screen w-64 bg-gray-900 border-r border-gray-700 flex items-center justify-center">
        <Loader />
      </div>
    )
  }

  return (
    <div className="h-screen w-64 bg-gray-900 border-r border-gray-700 flex flex-col text-sm">
      {/* Workspace Selector */}
      <div className="p-3 border-b border-gray-700">
        <WorkspaceSelector onWorkspaceCreate={toggleWorkspaceModal} />
      </div>

      {/* Sidebar Content */}
      <div className="flex-1 overflow-auto">
        {/* Favorites Section */}
        <div className="p-2">
          <div className="flex items-center justify-between px-2 py-1">
            <h3 className="text-xs font-medium text-gray-400 uppercase tracking-wide">Favorites</h3>
            <Button variant="ghost" size="sm" className="h-5 w-5 p-0 text-gray-400 hover:text-white">
              <Plus className="h-3 w-3" />
            </Button>
          </div>
          <div className="mt-1 space-y-1">
            <Link
              href="/favorites"
              className={cn(
                "flex items-center gap-2 px-2 py-1 rounded-sm text-sm",
                pathname === "/favorites" ? "bg-purple-600/20 text-purple-300" : "text-gray-300 hover:bg-gray-700",
              )}
            >
              <Star className="h-3 w-3" />
              <span>Add to favorites</span>
            </Link>
          </div>
        </div>

        {/* Navigation Links */}
        <div className="p-2">
          <div className="space-y-1">
            <Link
              href="/dashboard"
              className={cn(
                "flex items-center gap-2 px-2 py-1 rounded-sm text-sm",
                pathname === "/dashboard" ? "bg-purple-600/20 text-purple-300" : "text-gray-300 hover:bg-gray-700",
              )}
            >
              <Home className="h-4 w-4" />
              <span>Home</span>
            </Link>

            <Link
              href="/inbox"
              className={cn(
                "flex items-center gap-2 px-2 py-1 rounded-sm text-sm",
                pathname === "/inbox" ? "bg-purple-600/20 text-purple-300" : "text-gray-300 hover:bg-gray-700",
              )}
            >
              <Inbox className="h-4 w-4" />
              <span>Inbox</span>
            </Link>
          </div>
        </div>

        {/* Spaces Section */}
        <div className="p-2">
          <div className="flex items-center justify-between px-2 py-1">
            <h3 className="text-xs font-medium text-gray-400 uppercase tracking-wide">Spaces</h3>
            <Button 
              variant="ghost" 
              size="sm" 
              className="h-5 w-5 p-0 text-gray-400 hover:text-white"
              onClick={toggleSpaceModal}
            >
              <Plus className="h-3 w-3" />
            </Button>
          </div>

          <div className="mt-1 space-y-1">
            {spaces.map((space) => (
              <div key={space.id}>
                {/* Space Header */}
                <div className="group flex items-center justify-between hover:bg-gray-700 rounded-sm">
                  <button
                    onClick={() => toggleSpace(space.id)}
                    className="flex-1 flex items-center gap-2 px-2 py-1 text-sm text-gray-300"
                  >
                    {expandedSpaces[space.id] ? <ChevronDown className="h-3 w-3" /> : <ChevronRight className="h-3 w-3" />}
                    <div className="w-3 h-3 rounded-sm" style={{ backgroundColor: space.color }} />
                                          <Link
                        href={`/spaces/${space.id}`}
                        className={cn(
                          "flex-1 flex items-center gap-2 px-2 py-1 text-sm rounded-sm",
                          pathname === `/spaces/${space.id}` ? "bg-purple-600/20 text-purple-300" : "text-gray-300",
                        )}
                      >
                        {/* <div className="w-2 h-2 rounded-sm" style={{ backgroundColor: space.color }} />
                        <span>Overview</span> */}
                        <span className="truncate font-medium">{space.name}</span>
                      </Link>
                  </button>
                  <Button
                    variant="ghost"
                    size="sm"
                    className="opacity-0 group-hover:opacity-100 h-6 w-6 p-0 text-gray-400 hover:text-white"
                  >
                    <MoreHorizontal className="h-3 w-3" />
                  </Button>
                </div>

                {/* Space Content */}
                {expandedSpaces[space.id] && (
                  <div className="ml-3 mt-1 space-y-1">
                    {/* Space Overview Link */}
                    {/* <div className="group flex items-center justify-between hover:bg-gray-700 rounded-sm">

                      <Button
                        variant="ghost"
                        size="sm"
                        className="opacity-0 group-hover:opacity-100 h-6 w-6 p-0 text-gray-400 hover:text-white"
                      >
                        <MoreHorizontal className="h-3 w-3" />
                      </Button>
                    </div> */}

                    {/* Direct task lists (not in folders) */}
                    {getSpaceTaskLists(space.id).map((taskList: any) => (
                      <div key={taskList.id} className="group flex items-center justify-between hover:bg-gray-700 rounded-sm">
                        <Link
                          href={`/spaces/${space.id}/task-lists/${taskList.id}`}
                          className={cn(
                            "flex-1 flex items-center gap-2 px-2 py-1 text-sm rounded-sm",
                            pathname === `/spaces/${space.id}/task-lists/${taskList.id}` 
                              ? "bg-purple-600/20 text-purple-300" 
                              : "text-gray-300"
                          )}
                        >
                          <List className="h-3 w-3 text-gray-400" />
                          <span className="truncate">{taskList.name}</span>
                        </Link>
                        <Button
                          variant="ghost"
                          size="sm"
                          className="opacity-0 group-hover:opacity-100 h-6 w-6 p-0 text-gray-400 hover:text-white"
                        >
                          <MoreHorizontal className="h-3 w-3" />
                        </Button>
                      </div>
                    ))}

                    {/* Root folders and their nested content */}
                    {getRootFolders(space.id).map((folder: any) => 
                      renderFolder(space.id, folder)
                    )}
                  </div>
                )}
              </div>
            ))}
          </div>
        </div>

        {/* More Section */}
        <div className="p-2">
          <div className="flex items-center justify-between px-2 py-1">
            <h3 className="text-xs font-medium text-gray-400 uppercase tracking-wide">More</h3>
          </div>
          <div className="mt-1 space-y-1">
            <Link
              href="/calendar"
              className={cn(
                "flex items-center gap-2 px-2 py-1 rounded-sm text-sm",
                pathname === "/calendar" ? "bg-purple-600/20 text-purple-300" : "text-gray-300 hover:bg-gray-700",
              )}
            >
              <Calendar className="h-4 w-4" />
              <span>Calendar</span>
            </Link>

            <Link
              href="/time-tracking"
              className={cn(
                "flex items-center gap-2 px-2 py-1 rounded-sm text-sm",
                pathname === "/time-tracking" ? "bg-purple-600/20 text-purple-300" : "text-gray-300 hover:bg-gray-700",
              )}
            >
              <Clock className="h-4 w-4" />
              <span>Time Tracking</span>
            </Link>

            <Link
              href="/reports"
              className={cn(
                "flex items-center gap-2 px-2 py-1 rounded-sm text-sm",
                pathname === "/reports" ? "bg-purple-600/20 text-purple-300" : "text-gray-300 hover:bg-gray-700",
              )}
            >
              <BarChart2 className="h-4 w-4" />
              <span>Dashboards</span>
            </Link>

            <Link
              href="/archived"
              className={cn(
                "flex items-center gap-2 px-2 py-1 rounded-sm text-sm",
                pathname === "/archived" ? "bg-purple-600/20 text-purple-300" : "text-gray-300 hover:bg-gray-700",
              )}
            >
              <Archive className="h-4 w-4" />
              <span>Archived</span>
            </Link>

            <Link
              href="/trash"
              className={cn(
                "flex items-center gap-2 px-2 py-1 rounded-sm text-sm",
                pathname === "/trash" ? "bg-purple-600/20 text-purple-300" : "text-gray-300 hover:bg-gray-700",
              )}
            >
              <Trash2 className="h-4 w-4" />
              <span>Trash</span>
            </Link>
          </div>
        </div>
      </div>

      {/* Footer */}
      <div className="p-3 border-t border-gray-700">
        <div className="flex items-center justify-between">
          <Link href="/settings" className="flex items-center gap-2 text-sm text-gray-400 hover:text-gray-200">
            <Settings className="h-4 w-4" />
            <span>Settings</span>
          </Link>
          <Link href="/team" className="flex items-center gap-2 text-sm text-gray-400 hover:text-gray-200">
            <Users className="h-4 w-4" />
            <span>Invite</span>
          </Link>
        </div>
      </div>
    </div>
  )
}