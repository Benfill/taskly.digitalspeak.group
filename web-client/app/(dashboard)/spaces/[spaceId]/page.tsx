"use client"

import { useState, useEffect } from "react"
import { useParams } from "next/navigation"
import { Plus, Filter, SortAsc, CheckCircle, Circle, Clock, AlertCircle } from "lucide-react"
import { Button } from "@/components/ui/button"
import { Card, CardContent, CardHeader, CardTitle } from "@/components/ui/card"
import { Tabs, TabsContent, TabsList, TabsTrigger } from "@/components/ui/tabs"
import { Avatar, AvatarFallback, AvatarImage } from "@/components/ui/avatar"
import { Badge } from "@/components/ui/badge"
import { Task, TaskPriority } from "@/types/Task"
import { Status } from "@/types/Status"
import { Space } from "@/types/Space"
import { api } from "@/lib/api"
import { useWorkspace } from "@/lib/workspaceContext"
import Loader from "@/components/loader"

// Mock users - you should replace this with actual user data from your API
const mockUsers = {
  user1: { id: "user1", fullName: "John Doe", profilePicture: "" },
  user2: { id: "user2", fullName: "Jane Smith", profilePicture: "" },
  user3: { id: "user3", fullName: "Alex Johnson", profilePicture: "" },
}

export default function SpacePage() {
  const params = useParams()
  const spaceId = params.spaceId as string
  const { currentWorkspace, isLoading: workspaceLoading } = useWorkspace()
  
  const [tasks, setTasks] = useState<Task[]>([])
  const [space, setSpace] = useState<Space | null>(null)
  const [view, setView] = useState("list")
  const [isLoading, setIsLoading] = useState(true)
  const [error, setError] = useState<string | null>(null)

  useEffect(() => {
    const fetchSpaceData = async () => {
      if (!spaceId || workspaceLoading) return
      
      try {
        setIsLoading(true)
        setError(null)
        
        // Fetch space details
        const spaceResponse = await api.getSpace(spaceId)
        setSpace(spaceResponse)
        
        const tasksResponse = await api.getTasks(spaceId)
        const filteredTasks = tasksResponse.filter((task) => task.spaceId === spaceId)
        setTasks(filteredTasks)
        
      } catch (error) {
        console.error("Failed to fetch space data:", error)
        setError("Failed to load space data")
      } finally {
        setIsLoading(false)
      }
    }

    fetchSpaceData()
  }, [spaceId, workspaceLoading])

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

  // Loading state
  if (isLoading || workspaceLoading) {
    return (
     <Loader />
    )
  }

  // Error state
  if (error) {
    return (
      <div className="space-y-6">
        <div className="text-center py-12">
          <AlertCircle className="mx-auto h-12 w-12 text-red-500" />
          <h3 className="mt-2 text-lg font-medium text-gray-900">Error loading space</h3>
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
        <div>
          <h1 className="text-2xl font-bold">{space.name}</h1>
          <p className="text-muted-foreground">
            Manage your tasks and track progress • {currentWorkspace?.name}
          </p>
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
            <CardHeader>
              <CardTitle>Board View</CardTitle>
            </CardHeader>
            <CardContent>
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
              <CardTitle>Calendar View</CardTitle>
            </CardHeader>
            <CardContent>
              <p>Calendar view will be implemented here</p>
            </CardContent>
          </Card>
        </TabsContent>

        <TabsContent value="gantt">
          <Card>
            <CardHeader>
              <CardTitle>Gantt View</CardTitle>
            </CardHeader>
            <CardContent>
              <p>Gantt chart view will be implemented here</p>
            </CardContent>
          </Card>
        </TabsContent>
      </Tabs>
    </div>
  )
}