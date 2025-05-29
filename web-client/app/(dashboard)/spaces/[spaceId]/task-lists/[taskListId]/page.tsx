"use client"

import { useState, useEffect } from "react"
import { useParams } from "next/navigation"
import { Plus, Filter, SortAsc, CheckCircle, Circle, Clock, AlertCircle, ArrowLeft, List as ListIcon } from "lucide-react"
import { Button } from "@/components/ui/button"
import { Card, CardContent, CardHeader } from "@/components/ui/card"
import { Tabs, TabsContent, TabsList, TabsTrigger } from "@/components/ui/tabs"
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

// Mock users - you should replace this with actual user data from your API
const mockUsers = {
  user1: { id: "user1", fullName: "John Doe", profilePicture: "" },
  user2: { id: "user2", fullName: "Jane Smith", profilePicture: "" },
  user3: { id: "user3", fullName: "Alex Johnson", profilePicture: "" },
}

export default function SpaceOrTaskListPage() {
  const params = useParams()
  const spaceId = params.spaceId as string
  const taskListId = params.taskListId as string // This will be undefined if we're on space overview
  const { currentWorkspace, isLoading: workspaceLoading } = useWorkspace()
  
  const [tasks, setTasks] = useState<Task[]>([])
  const [space, setSpace] = useState<Space | null>(null)
  const [currentTaskList, setCurrentTaskList] = useState<TaskList | null>(null)
  const [view, setView] = useState("list")
  const [isLoading, setIsLoading] = useState(true)
  const [error, setError] = useState<string | null>(null)

  // Determine if we're showing a specific task list or space overview
  const isTaskListView = !!taskListId
  const isSpaceOverview = !taskListId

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
          const taskListResponse = await api.getTaskList(taskListId)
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

  const getStatusIcon = (status: Status) => {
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

  const getPriorityBadge = (priority: TaskPriority) => {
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

  const getInitials = (name: string) => {
    return name
      .split(" ")
      .map((part) => part[0])
      .join("")
      .toUpperCase()
  }

  const getStatusDisplayName = (status: Status) => {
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

  // Get task lists for space overview
  const getSpaceTaskLists = (): TaskList[] => {
    return space?.lists || []
  }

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
              <div className="w-4 h-4 rounded-sm" style={{ backgroundColor: space.color }} />
              <h1 className="text-2xl font-bold">
                {space.name}
                {isTaskListView && currentTaskList && (
                  <>
                    <span className="text-gray-400 mx-2">/</span>
                    <span className="flex items-center gap-2">
                      <ListIcon className="h-5 w-5" />
                      {currentTaskList.name}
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
          <Button size="sm">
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

      {/* Show space overview or task list tasks */}
      {isSpaceOverview ? (
        // Space Overview - Show all task lists and folders
        <Card>
          <CardHeader>
            <h3 className="text-lg font-semibold">Task Lists & Folders</h3>
          </CardHeader>
          <CardContent>
            {getSpaceTaskLists().length === 0 ? (
              <div className="text-center py-8 text-muted-foreground">
                <ListIcon className="mx-auto h-12 w-12 mb-4" />
                <h3 className="text-lg font-medium">No task lists yet</h3>
                <p className="text-sm">Create your first task list to get started.</p>
              </div>
            ) : (
              <div className="space-y-2">
                {getSpaceTaskLists().map((taskList) => {
                  const taskCount = tasks.filter(task => task.listId === taskList.id).length
                  return (
                    <Link
                      key={taskList.id}
                      href={`/spaces/${spaceId}/task-lists/${taskList.id}`}
                      className="flex items-center justify-between p-4 border rounded-lg hover:bg-gray-50 transition-colors"
                    >
                      <div className="flex items-center gap-3">
                        <ListIcon className="h-5 w-5 text-gray-500" />
                        <div>
                          <h4 className="font-medium">{taskList.name}</h4>
                          {taskList.settings?.color && (
                            <div className="flex items-center gap-2 mt-1">
                              <div 
                                className="w-3 h-3 rounded-sm" 
                                style={{ backgroundColor: taskList.settings.color }} 
                              />
                              <span className="text-sm text-muted-foreground">
                                {taskCount} {taskCount === 1 ? 'task' : 'tasks'}
                              </span>
                            </div>
                          )}
                        </div>
                      </div>
                      <Badge variant="outline">{taskCount}</Badge>
                    </Link>
                  )
                })}
              </div>
            )}
          </CardContent>
        </Card>
      ) : (
        // Task List View - Show tasks in different views
        <Tabs defaultValue="list" value={view} onValueChange={setView}>
          <TabsList>
            <TabsTrigger value="list">List</TabsTrigger>
            <TabsTrigger value="board">Board</TabsTrigger>
            <TabsTrigger value="calendar">Calendar</TabsTrigger>
            <TabsTrigger value="gantt">Gantt</TabsTrigger>
          </TabsList>

          <TabsContent value="list" className="space-y-4">
            <Card>
              <CardContent className="p-0">
                <div className="border-b">
                  <div className="grid grid-cols-12 gap-4 p-4 text-sm font-medium text-muted-foreground">
                    <div className="col-span-6">Task</div>
                    <div className="col-span-2">Status</div>
                    <div className="col-span-2">Priority</div>
                    <div className="col-span-1">Assignee</div>
                    <div className="col-span-1">Due Date</div>
                  </div>
                </div>

                <div className="divide-y">
                  {tasks.length === 0 ? (
                    <div className="p-8 text-center text-muted-foreground">
                      <Circle className="mx-auto h-12 w-12 mb-4" />
                      <h3 className="text-lg font-medium">No tasks yet</h3>
                      <p className="text-sm">Create your first task to get started.</p>
                    </div>
                  ) : (
                    tasks.map((task) => (
                      <div
                        key={task.id}
                        className="grid grid-cols-12 gap-4 p-4 items-center hover:bg-gray-50 cursor-pointer"
                      >
                        <div className="col-span-6">
                          <div className="font-medium">{task.name}</div>
                          <div className="text-sm text-muted-foreground line-clamp-1">{task.description}</div>
                        </div>
                        <div className="col-span-2 flex items-center gap-2">
                          {getStatusIcon(task.status)}
                          <span className="text-sm">{getStatusDisplayName(task.status)}</span>
                        </div>
                        <div className="col-span-2">{getPriorityBadge(task.priority)}</div>
                        <div className="col-span-1">
                          {task.assigneeId && (
                            <Avatar className="h-8 w-8">
                              <AvatarImage
                                src={
                                  mockUsers[task.assigneeId as keyof typeof mockUsers]?.profilePicture || ""
                                }
                              />
                              <AvatarFallback>
                                {getInitials(mockUsers[task.assigneeId as keyof typeof mockUsers]?.fullName || "")}
                              </AvatarFallback>
                            </Avatar>
                          )}
                        </div>
                        <div className="col-span-1 text-sm">
                          {task.dueDate ? new Date(task.dueDate).toLocaleDateString() : "-"}
                        </div>
                      </div>
                    ))
                  )}
                </div>
              </CardContent>
            </Card>
          </TabsContent>

          <TabsContent value="board">
            <Card>
              <CardContent className="p-6">
                <div className="grid grid-cols-1 md:grid-cols-4 gap-4">
                  {["TO_DO", "IN_PROGRESS", "COMPLETE", "CANCELED"].map((statusName) => {
                    const statusTasks = tasks.filter((task) => task.status.name === statusName)
                    const statusConfig = {
                      TO_DO: { label: "To Do", bg: "bg-gray-100" },
                      IN_PROGRESS: { label: "In Progress", bg: "bg-blue-100" },
                      COMPLETE: { label: "Complete", bg: "bg-green-100" },
                      CANCELED: { label: "Canceled", bg: "bg-gray-100" },
                    }

                    return (
                      <div key={statusName} className="space-y-2">
                        <div className={`font-medium text-sm p-2 rounded-md ${statusConfig[statusName as keyof typeof statusConfig].bg}`}>
                          {statusConfig[statusName as keyof typeof statusConfig].label} ({statusTasks.length})
                        </div>
                        {statusTasks.map((task) => (
                          <Card key={task.id} className="cursor-pointer hover:shadow-md transition-shadow">
                            <CardContent className="p-3">
                              <div className="font-medium">{task.name}</div>
                              <div className="text-xs text-muted-foreground mt-1 line-clamp-2">{task.description}</div>
                              <div className="flex items-center justify-between mt-2">
                                {getPriorityBadge(task.priority)}
                                {task.assigneeId && (
                                  <Avatar className="h-6 w-6">
                                    <AvatarFallback className="text-xs">
                                      {getInitials(mockUsers[task.assigneeId as keyof typeof mockUsers]?.fullName || "")}
                                    </AvatarFallback>
                                  </Avatar>
                                )}
                              </div>
                            </CardContent>
                          </Card>
                        ))}
                        {statusTasks.length === 0 && (
                          <div className="text-center py-4 text-sm text-muted-foreground">
                            No tasks
                          </div>
                        )}
                      </div>
                    )
                  })}
                </div>
              </CardContent>
            </Card>
          </TabsContent>

          <TabsContent value="calendar">
            <Card>
              <CardHeader>
                <h3 className="text-lg font-semibold">Calendar View</h3>
              </CardHeader>
              <CardContent>
                <p>Calendar view will be implemented here</p>
              </CardContent>
            </Card>
          </TabsContent>

          <TabsContent value="gantt">
            <Card>
              <CardHeader>
                <h3 className="text-lg font-semibold">Gantt View</h3>
              </CardHeader>
              <CardContent>
                <p>Gantt chart view will be implemented here</p>
              </CardContent>
            </Card>
          </TabsContent>
        </Tabs>
      )}
    </div>
  )
}