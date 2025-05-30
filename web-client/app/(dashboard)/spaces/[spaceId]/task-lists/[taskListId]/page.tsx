"use client"

import { useState } from "react" // Removed useEffect, useParams, etc. as they are in layout
import { Card, CardContent, CardHeader } from "@/components/ui/card"
import { Tabs, TabsContent, TabsList, TabsTrigger } from "@/components/ui/tabs"
import { Avatar, AvatarFallback } from "@/components/ui/avatar" // Removed AvatarImage as it's not directly used
import { Circle } from "lucide-react" // Only import icons directly used in this page content
import { Task } from "@/types/Task" // Only import types directly used in this page content
import { Status } from "@/types/Status"
import { TaskList } from "@/types/TaskList"

// Import helper functions and mockUsers from the layout
import { getStatusIcon, getPriorityBadge, getInitials, getStatusDisplayName } from "../../layout"
import {  mockUsers } from "../../layout" // Assuming mockUsers is also exported

interface TaskListPageProps {
  params: {
    spaceId: string
    taskListId: string
  }
}

export default function TaskListPage({ params }: TaskListPageProps) {
  const { spaceId, taskListId } = params // Get params from props, not useParams
  // State for view is still local to this page
  const [view, setView] = useState("list")

  // Mock data for tasks within this task list (will be replaced by actual data passed via context or fetched within the layout)
  // For now, let's simulate the tasks that would be available to this page
  const tasks: Task[] = [
    // These tasks would typically come from the layout or a shared context
    // For demonstration purposes, assume these are filtered by taskListId already.
    {
      id: "task1",
      name: "Design landing page",
      description: "Create wireframes and mockups for the new landing page.",
      status: { id: "s1", name: "IN_PROGRESS", color: "#3B82F6" } as Status,
      priority: "HIGH",
      assigneeId: "user1",
      dueDate: "2025-06-15T00:00:00Z",
      listId: taskListId,
      spaceId: spaceId
    },
    {
      id: "task2",
      name: "Develop API endpoints",
      description: "Implement REST API for user authentication and data management.",
      status: { id: "s2", name: "TO_DO", color: "#6B7280" } as Status,
      priority: "URGENT",
      assigneeId: "user2",
      dueDate: "2025-06-10T00:00:00Z",
      listId: taskListId,
      spaceId: spaceId
    },
    {
      id: "task3",
      name: "Prepare marketing materials",
      description: "Create brochures, flyers, and social media content.",
      status: { id: "s3", name: "COMPLETE", color: "#10B981" } as Status,
      priority: "NORMAL",
      assigneeId: "user3",
      dueDate: "2025-05-20T00:00:00Z",
      listId: taskListId,
      spaceId: spaceId
    },
    {
      id: "task4",
      name: "Review Q2 financial reports",
      description: "Analyze Q2 financial data and prepare summary for stakeholders.",
      status: { id: "s4", name: "IN_PROGRESS", color: "#3B82F6" } as Status,
      priority: "LOW",
      assigneeId: "user1",
      dueDate: "2025-06-30T00:00:00Z",
      listId: taskListId,
      spaceId: spaceId
    },
  ];

  // In a real application, the tasks for this specific taskListId would be passed down from the layout or fetched here.
  // For now, we'll use a filtered subset of the mock data assuming the layout provides the full set.
  // This is a placeholder for how you would receive tasks in a real application, e.g., via context or props.
  const currentTasks = tasks.filter(task => task.listId === taskListId);


  return (
    // The main div and top sections are now handled by the layout.
    // This page only renders the unique content for a specific task list view.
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
              {currentTasks.length === 0 ? (
                <div className="p-8 text-center text-muted-foreground">
                  <Circle className="mx-auto h-12 w-12 mb-4" />
                  <h3 className="text-lg font-medium">No tasks yet</h3>
                  <p className="text-sm">Create your first task to get started.</p>
                </div>
              ) : (
                currentTasks.map((task) => (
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
                          {/* AvatarImage is commented out because mockUsers.profilePicture is empty */}
                          {/* <AvatarImage src={mockUsers[task.assigneeId as keyof typeof mockUsers]?.profilePicture || ""} /> */}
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
                const statusTasks = currentTasks.filter((task) => task.status.name === statusName)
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
  )
}