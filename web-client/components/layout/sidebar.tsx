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
  Folder,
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

export function Sidebar() {
  const pathname = usePathname()
  const [spaces, setSpaces] = useState<Space[]>([])
  const [taskLists, setTaskLists] = useState<TaskList[]>([])
  const [expandedSpaces, setExpandedSpaces] = useState<Record<string, boolean>>({})
  const [expandedFolders, setExpandedFolders] = useState<Record<string, boolean>>({})
  const { currentWorkspace, isLoading } = useWorkspace()
  const [loading, setLoading] = useState(false)

  useEffect(() => {
    if (!currentWorkspace?.id) return
    
    setLoading(true)
    const fetchData = async () => {
      try {
        const spacesResp = await api.getSpaces(currentWorkspace.id)
        setSpaces(spacesResp)
        
        // Fetch task lists for each space
        const taskListPromises = spacesResp.map(space => 
          api.getTaskLists(space.id).catch(() => [])
        )
        const taskListsResponses = await Promise.all(taskListPromises)
        const allTaskLists = taskListsResponses.flat()
        setTaskLists(allTaskLists)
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

  const getTaskListsForSpace = (spaceId: string) => {
    return taskLists.filter(tl => tl.spaceId === spaceId && !tl.folderId)
  }

  const getTaskListsInFolder = (folderId: string) => {
    return taskLists.filter(tl => tl.folderId === folderId)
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
        <WorkspaceSelector />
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

                    {/* Task Lists and Folders */}
                    {getTaskListsForSpace(space.id).map((taskList) => (
                      <div key={taskList.id}>
                        {taskList.isFolder ? (
                          // Folder
                          <div>
                            <button
                              onClick={() => toggleFolder(taskList.id)}
                              className="w-full flex items-center justify-between px-3 py-2 text-sm rounded-md hover:bg-gray-100"
                            >
                              <div className="flex items-center gap-2">
                                <Folder size={14} className="text-gray-500" />
                                <span>{taskList.name}</span>
                              </div>
                              {expandedFolders[taskList.id] ? <ChevronDown size={12} /> : <ChevronRight size={12} />}
                            </button>
                            
                            {/* Task Lists inside Folder */}
                            {expandedFolders[taskList.id] && (
                              <div className="ml-4 mt-1 space-y-1">
                                {getTaskListsInFolder(taskList.id).map((nestedTaskList) => (
                                  <Link
                                    key={nestedTaskList.id}
                                    href={`/spaces/${space.id}/task-lists/${nestedTaskList.id}`}
                                    className={cn(
                                      "flex items-center gap-2 px-3 py-2 text-sm rounded-md",
                                      pathname === `/spaces/${space.id}/task-lists/${nestedTaskList.id}` 
                                        ? "bg-primary/10 text-primary" 
                                        : "hover:bg-gray-100"
                                    )}
                                  >
                                    <List size={12} className="text-gray-500" />
                                    <span>{nestedTaskList.name}</span>
                                  </Link>
                                ))}
                                
                                {/* Add Task List to Folder */}
                                <button className="w-full flex items-center gap-2 px-3 py-2 text-xs text-gray-500 hover:bg-gray-100 rounded-md">
                                  <Plus size={12} />
                                  <span>Add List</span>
                                </button>
                              </div>
                            )}
                          </div>
                        ) : (
                          // Regular Task List
                          <Link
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
                        )}
                      </div>
                    ))}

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