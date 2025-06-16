"use client"

import { useState, useEffect } from "react"
import { useParams } from "next/navigation"
import { Plus, Filter, SortAsc, CheckCircle, Circle, Clock, AlertCircle, ArrowLeft, List as ListIcon } from "lucide-react"
import { Button } from "@/components/ui/button"
import { Card, CardContent } from "@/components/ui/card"
import { Avatar, AvatarFallback, AvatarImage } from "@/components/ui/avatar"
import { Badge } from "@/components/ui/badge"
import { Task, TaskPriority } from "@/types/Task"
import { Status } from "@/types/Status"
import { Space } from "@/types/Space"
import { TaskList } from "@/types/TaskList"
import { api } from "@/lib/api"
import { useWorkspace } from "@/lib/workspaceContext"
import Loader from "@/components/loader"
import Link from "next/link"
import { CreateTaskModal } from "@/components/task/create-task-modal"
import CreateSpaceForm from "@/components/space/create-space-modal"
import { useSpace } from "@/lib/SpaceContext"
import { useTaskActions } from "@/lib/taskContext"
import { TaskTypeResp } from "@/types/TaskType"


// Mock users - you should replace this with actual user data from your API
export const mockUsers = {
  user1: { id: "user1", fullName: "John Doe", profilePicture: "" },
  user2: { id: "user2", fullName: "Jane Smith", profilePicture: "" },
  user3: { id: "user3", fullName: "Alex Johnson", profilePicture: "" },
}

// Helper functions (moved from page.tsx)
export const getStatusIcon = (status: Status) => {
  switch (status.name) {
    case "COMPLETE":
      return <CheckCircle className="h-4 w-4 text-green-500" />
    case "IN_PROGRESS":
      return <Clock className="h-4 w-4 text-blue-500" />
    case "TO_DO":
      return <Circle className="h-4 w-4 text-gray-500" />
    case "CANCELED":
      return <AlertCircle className="h-4 w-4 text-gray-500" />
    default:
      return <Circle className="h-4 w-4 text-gray-500" />
  }
}

export const getPriorityBadge = (priority: TaskPriority) => {
  switch (priority) {
    case "URGENT":
      return <Badge variant="destructive">Urgent</Badge>
    case "HIGH":
      return (
        <Badge variant="outline" className="bg-orange-100 text-orange-800 hover:bg-orange-100">
          High
        </Badge>
      )
    case "NORMAL":
      return (
        <Badge variant="outline" className="bg-blue-100 text-blue-800 hover:bg-blue-100">
          Normal
        </Badge>
      )
    case "LOW":
      return (
        <Badge variant="outline" className="bg-gray-100 text-gray-800 hover:bg-gray-100">
          Low
        </Badge>
      )
    default:
      return null
  }
}

export const getInitials = (name: string) => {
  return name
    .split(" ")
    .map((part) => part[0])
    .join("")
    .toUpperCase()
}

export const getStatusDisplayName = (status: Status) => {
  switch (status.name) {
    case "TO_DO":
      return "To Do"
    case "IN_PROGRESS":
      return "In Progress"
    case "COMPLETE":
      return "Complete"
    case "CANCELED":
      return "Canceled"
    default:
      return status.name
  }
}

interface SpaceLayoutProps {
  children: React.ReactNode
  params: {
    spaceId: string
    taskListId?: string // taskListId can be optional if it's the space overview page
  }
}

export default function SpaceLayout({ children, params }: SpaceLayoutProps) {
  const { spaceId, taskListId } = params // Destructure params from props
  const { currentWorkspace, isLoading: workspaceLoading } = useWorkspace()
    const { createSpace, isSpaceModalOpen} = useSpace()
  const [tasks, setTasks] = useState<Task[]>([])
  const [space, setSpace] = useState<Space | null>(null)
  const [currentTaskList, setCurrentTaskList] = useState<TaskList | null>(null)
  const [isLoading, setIsLoading] = useState(false)
  const [isCreationModalOpen, setIsCreationModalOpen] = useState(false);
  const [error, setError] = useState<string | null>(null)
  const { isTaskModalOpen } = useTaskActions();
  const [statuses, setStatuses] = useState<Status[]>([])
  const [taskTypes, setTaskTypes] = useState<TaskTypeResp[]>([])


  // Determine if we're showing a specific task list or space overview
  const isTaskListView = !!taskListId
  // const isSpaceOverview = !taskListId // Not directly needed in layout

  useEffect(() => {
    const fetchData = async () => {
      if (!spaceId || workspaceLoading) return
      
      try {
        setIsLoading(true)
        setError(null)
        
        // Fetch space details
        const spaceResponse = await api.getSpace(spaceId)
        setSpace(spaceResponse)
        
        if (isTaskListView) {
          // Fetch specific task list and its tasks
          const taskListResponse = await api.getTaskList(taskListId as string) // Cast as string, as isTaskListView ensures it's present
          setCurrentTaskList(taskListResponse)
          
          const tasksResponse = await api.getTasks(spaceId)
          const filteredTasks = tasksResponse.filter((task) => task.listId === taskListId)
          setTasks(filteredTasks)
        } else {
          // Fetch all tasks for space overview
          const tasksResponse = await api.getTasks(spaceId)
          const filteredTasks = tasksResponse.filter((task) => task.spaceId === spaceId)
          setTasks(filteredTasks)
        }
        
      } catch (error) {
        console.error("Failed to fetch data:", error)
        setError("Failed to load data")
      } finally {
        setIsLoading(false)
      }
    }

    fetchData()
  }, [spaceId, taskListId, workspaceLoading, isTaskListView])


  useEffect(() => {
  const fetchData = async () => {
    try {
      const [statusesResponse, taskTypesResponse] = await Promise.all([
        api.getStatuses(),
        api.getTaskTypes() // assuming you have this method
      ])
      setStatuses(statusesResponse)
      setTaskTypes(taskTypesResponse)
    } catch (error) {
      console.error('Failed to fetch statuses or task types:', error)
    }
  }

  fetchData()
}, [])
  // Get tasks count for each status
  const getTasksCountByStatus = () => {
    const statusCounts = {
      TO_DO: 0,
      IN_PROGRESS: 0,
      COMPLETE: 0,
      CANCELED: 0
    }
    
    tasks.forEach(task => {
      if (task.status.name in statusCounts) {
        statusCounts[task.status.name as keyof typeof statusCounts]++
      }
    })
    
    return statusCounts
  }

  function toggleCreationModal(){
    setIsCreationModalOpen(!isCreationModalOpen)
  }

  // Loading state
  if (isLoading || workspaceLoading) {
    return <Loader />
  }
  




  // Error state
  if (error) {
    return (
      <div className="space-y-6">
        <div className="text-center py-12">
          <AlertCircle className="mx-auto h-12 w-12 text-red-500" />
          <h3 className="mt-2 text-lg font-medium text-gray-900">Error loading data</h3>
          <p className="mt-1 text-sm text-gray-500">{error}</p>
          <Button
            onClick={() => window.location.reload()}
            className="mt-4"
            variant="outline"
          >
            Try Again
          </Button>
        </div>
      </div>
    )
  }

  // Space not found
  if (!space) {
    return (
      <div className="space-y-6">
        <div className="text-center py-12">
          <AlertCircle className="mx-auto h-12 w-12 text-gray-400" />
          <h3 className="mt-2 text-lg font-medium text-gray-900">Space not found</h3>
          <p className="mt-1 text-sm text-gray-500">The space you're looking for doesn't exist.</p>
        </div>
      </div>
    )
  }

  return (
    <div className="space-y-6">
      <div className="flex items-center justify-between">
        <div className="flex items-center gap-4">
          {isTaskListView && (
            <Link href={`/spaces/${spaceId}`}>
              <Button variant="ghost" size="sm">
                <ArrowLeft className="mr-2 h-4 w-4" />
                Back to Space
              </Button>
            </Link>
          )}
          <div>
            <div className="flex items-center gap-2">
              <div className="w-4 h-4 rounded-sm" style={{ backgroundColor: space!.color }} />
              <h1 className="text-2xl font-bold">
                {space!.name}
                {isTaskListView && currentTaskList && (
                  <>
                    <span className="text-gray-400 mx-2">/</span>
                    <span className="flex items-center gap-2">
                      <ListIcon className="h-5 w-5" />
                      {currentTaskList!.name}
                    </span>
                  </>
                )}
              </h1>
            </div>
            <p className="text-muted-foreground">
              {isTaskListView 
                ? `Tasks in ${currentTaskList?.name} • ${currentWorkspace?.name}`
                : `Manage your tasks and track progress • ${currentWorkspace?.name}`
              }
            </p>
          </div>
        </div>
        <div className="flex items-center gap-2">
          <Button variant="outline" size="sm">
            <Filter className="mr-2 h-4 w-4" />
            Filter
          </Button>
          <Button variant="outline" size="sm">
            <SortAsc className="mr-2 h-4 w-4" />
            Sort
          </Button>
          <Button onClick={toggleCreationModal} size="sm">
            <Plus className="mr-2 h-4 w-4" />
            New Task
          </Button>
        </div>
      </div>

      {/* Show overview cards for space or task list stats */}
      <div className="grid grid-cols-1 md:grid-cols-4 gap-4">
        {Object.entries(getTasksCountByStatus()).map(([status, count]) => {
          const statusConfig = {
            TO_DO: { label: "To Do", color: "text-gray-600", bg: "bg-gray-100" },
            IN_PROGRESS: { label: "In Progress", color: "text-blue-600", bg: "bg-blue-100" },
            COMPLETE: { label: "Complete", color: "text-green-600", bg: "bg-green-100" },
            CANCELED: { label: "Canceled", color: "text-gray-600", bg: "bg-gray-100" },
          }
          
          const config = statusConfig[status as keyof typeof statusConfig]
          
          return (
            <Card key={status}>
              <CardContent className="p-4">
                <div className="flex items-center justify-between">
                  <div>
                    <p className="text-sm font-medium text-muted-foreground">{config.label}</p>
                    <p className="text-2xl font-bold">{count}</p>
                  </div>
                  <div className={`p-2 rounded-lg ${config.bg}`}>
                    {getStatusIcon({ name: status } as unknown as Status)}
                  </div>
                </div>
              </CardContent>
            </Card>
          )
        })}
      </div>
          {isSpaceModalOpen && <CreateSpaceForm onSubmit={createSpace} />}
      <CreateTaskModal isOpen={isTaskModalOpen} listId={taskListId!} spaceId={spaceId}  statuses={statuses} taskTypes={taskTypes}/>
      {/* This is where the page content will be rendered */}
      {children}
    </div>
  )
}
