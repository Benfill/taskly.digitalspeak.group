"use client"

import { useState, useEffect } from "react"
import { useParams } from "next/navigation"
import { Plus, Filter, SortAsc, CheckCircle, Circle, Clock, AlertCircle } from "lucide-react"
import { Button } from "@/components/ui/button"
import { Card, CardContent, CardHeader, CardTitle } from "@/components/ui/card"
import { Tabs, TabsContent, TabsList, TabsTrigger } from "@/components/ui/tabs"
import { Avatar, AvatarFallback, AvatarImage } from "@/components/ui/avatar"
import { Badge } from "@/components/ui/badge"
import type { Task, TaskStatus, TaskPriority } from "@/lib/api"

// Mock data
const mockTasks: Task[] = [
  {
    id: "1",
    name: "Design new landing page",
    description: "Create wireframes and mockups for the new marketing landing page",
    status: "IN_PROGRESS",
    priority: "HIGH",
    assigneeId: "user1",
    dueDate: "2023-12-15",
    spaceId: "1",
    tags: ["design", "marketing"],
  },
  {
    id: "2",
    name: "Implement authentication flow",
    description: "Add login, registration and password reset functionality",
    status: "TO_DO",
    priority: "URGENT",
    assigneeId: "user2",
    dueDate: "2023-12-10",
    spaceId: "1",
    tags: ["development", "security"],
  },
  {
    id: "3",
    name: "Write API documentation",
    description: "Document all API endpoints for the developer portal",
    status: "COMPLETE",
    priority: "NORMAL",
    assigneeId: "user1",
    dueDate: "2023-12-05",
    spaceId: "1",
    tags: ["documentation"],
  },
  {
    id: "4",
    name: "Fix navigation bug on mobile",
    description: "The dropdown menu is not working correctly on small screens",
    status: "IN_PROGRESS",
    priority: "HIGH",
    assigneeId: "user3",
    dueDate: "2023-12-08",
    spaceId: "1",
    tags: ["bug", "mobile"],
  },
]

const mockUsers = {
  user1: { id: "user1", fullName: "John Doe", profilePicture: "" },
  user2: { id: "user2", fullName: "Jane Smith", profilePicture: "" },
  user3: { id: "user3", fullName: "Alex Johnson", profilePicture: "" },
}

const mockSpace = {
  id: "1",
  name: "Product Development",
  color: "#3b82f6",
  isPrivate: false,
  teamId: "1",
}

export default function SpacePage() {
  const params = useParams()
  const spaceId = params.spaceId as string
  const [tasks, setTasks] = useState<Task[]>([])
  const [space, setSpace] = useState(mockSpace)
  const [view, setView] = useState("list")

  useEffect(() => {
    // In a real app, this would fetch from the API
    setTasks(mockTasks.filter((task) => task.spaceId === spaceId))
  }, [spaceId])

  const getStatusIcon = (status: TaskStatus) => {
    switch (status) {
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

  return (
    <div className="space-y-6">
      <div className="flex items-center justify-between">
        <div>
          <h1 className="text-2xl font-bold">{space.name}</h1>
          <p className="text-muted-foreground">Manage your tasks and track progress</p>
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
                {tasks.map((task) => (
                  <div
                    key={task.id}
                    className="grid grid-cols-12 gap-4 p-4 items-center hover:bg-gray-50 cursor-pointer"
                  >
                    <div className="col-span-6">
                      <div className="font-medium">{task.name}</div>
                      <div className="text-sm text-muted-foreground line-clamp-1">{task.description}</div>
                    </div>
                    <div className="col-span-2 flex items-center gap-2">
                      {getStatusIcon(task.status as TaskStatus)}
                      <span className="text-sm">
                        {task.status === "TO_DO"
                          ? "To Do"
                          : task.status === "IN_PROGRESS"
                            ? "In Progress"
                            : task.status === "COMPLETE"
                              ? "Complete"
                              : "Canceled"}
                      </span>
                    </div>
                    <div className="col-span-2">{getPriorityBadge(task.priority as TaskPriority)}</div>
                    <div className="col-span-1">
                      {task.assigneeId && (
                        <Avatar className="h-8 w-8">
                          <AvatarImage
                            src={
                              mockUsers[task.assigneeId as keyof typeof mockUsers]?.profilePicture || "/placeholder.svg"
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
                ))}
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
                <div className="space-y-2">
                  <div className="font-medium text-sm p-2 bg-gray-100 rounded-md">To Do</div>
                  {tasks
                    .filter((task) => task.status === "TO_DO")
                    .map((task) => (
                      <Card key={task.id} className="cursor-pointer hover:shadow-md transition-shadow">
                        <CardContent className="p-3">
                          <div className="font-medium">{task.name}</div>
                          <div className="text-xs text-muted-foreground mt-1 line-clamp-2">{task.description}</div>
                          <div className="flex items-center justify-between mt-2">
                            {getPriorityBadge(task.priority as TaskPriority)}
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
                </div>

                <div className="space-y-2">
                  <div className="font-medium text-sm p-2 bg-blue-100 rounded-md">In Progress</div>
                  {tasks
                    .filter((task) => task.status === "IN_PROGRESS")
                    .map((task) => (
                      <Card key={task.id} className="cursor-pointer hover:shadow-md transition-shadow">
                        <CardContent className="p-3">
                          <div className="font-medium">{task.name}</div>
                          <div className="text-xs text-muted-foreground mt-1 line-clamp-2">{task.description}</div>
                          <div className="flex items-center justify-between mt-2">
                            {getPriorityBadge(task.priority as TaskPriority)}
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
                </div>

                <div className="space-y-2">
                  <div className="font-medium text-sm p-2 bg-green-100 rounded-md">Complete</div>
                  {tasks
                    .filter((task) => task.status === "COMPLETE")
                    .map((task) => (
                      <Card key={task.id} className="cursor-pointer hover:shadow-md transition-shadow">
                        <CardContent className="p-3">
                          <div className="font-medium">{task.name}</div>
                          <div className="text-xs text-muted-foreground mt-1 line-clamp-2">{task.description}</div>
                          <div className="flex items-center justify-between mt-2">
                            {getPriorityBadge(task.priority as TaskPriority)}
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
                </div>

                <div className="space-y-2">
                  <div className="font-medium text-sm p-2 bg-gray-100 rounded-md">Canceled</div>
                  {tasks
                    .filter((task) => task.status === "CANCELED")
                    .map((task) => (
                      <Card key={task.id} className="cursor-pointer hover:shadow-md transition-shadow">
                        <CardContent className="p-3">
                          <div className="font-medium">{task.name}</div>
                          <div className="text-xs text-muted-foreground mt-1 line-clamp-2">{task.description}</div>
                          <div className="flex items-center justify-between mt-2">
                            {getPriorityBadge(task.priority as TaskPriority)}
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
                </div>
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
