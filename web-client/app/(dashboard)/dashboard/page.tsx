"use client"

import { useEffect, useState } from "react"
import Link from "next/link"
import { useAuth } from "@/lib/auth"
import { Card, CardContent, CardDescription, CardHeader, CardTitle } from "@/components/ui/card"
import { Button } from "@/components/ui/button"
import { Tabs, TabsContent, TabsList, TabsTrigger } from "@/components/ui/tabs"
import { CheckCircle2, Clock, AlertCircle, Calendar, BarChart2, Plus } from "lucide-react"
import { CreateTaskModal } from "@/components/task/create-task-modal"
import { useTaskActions } from "@/lib/taskContext"
import { Status } from "@/types/Status"
import { TaskTypeResp } from "@/types/TaskType"
import { api } from "@/lib/api"

export default function DashboardPage() {
  const { user } = useAuth()
  const [activeTab, setActiveTab] = useState("overview")
  const {toggleTaskModal} = useTaskActions();
    const [statuses, setStatuses] = useState<Status[]>([])
    const [taskTypes, setTaskTypes] = useState<TaskTypeResp[]>([])
      const { isTaskModalOpen } = useTaskActions();
        // const { spaceId, taskListId } = params // Destructure params from props

  // Mock data
  const stats = {
    tasksCompleted: 12,
    tasksInProgress: 5,
    tasksOverdue: 2,
    upcomingDeadlines: 3,
  }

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

  const recentActivity = [
    { id: "1", action: "completed task", task: "Update landing page copy", time: "2 hours ago" },
    { id: "2", action: "created task", task: "Design new logo concepts", time: "4 hours ago" },
    { id: "3", action: "commented on", task: "Q4 Marketing Strategy", time: "1 day ago" },
  ]

  return (
    <div className="space-y-6">
      <div className="flex items-center justify-between">
        <h1 className="text-2xl font-bold">Welcome back, {user?.fullName || "User"}</h1>
        <Button onClick={toggleTaskModal}>
          <Plus className="mr-2 h-4 w-4" />
          New Task
        </Button>
      </div>

       {/* <CreateTaskModal isOpen={isTaskModalOpen} listId={taskListId!} spaceId={spaceId}  statuses={statuses} taskTypes={taskTypes}/> */}
      <Tabs defaultValue="overview" value={activeTab} onValueChange={setActiveTab}>
        <TabsList>
          <TabsTrigger value="overview">Overview</TabsTrigger>
          <TabsTrigger value="my-tasks">My Tasks</TabsTrigger>
          <TabsTrigger value="calendar">Calendar</TabsTrigger>
          <TabsTrigger value="reports">Reports</TabsTrigger>
        </TabsList>

        <TabsContent value="overview" className="space-y-4">
          <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-4 gap-4">
            <Card>
              <CardHeader className="flex flex-row items-center justify-between pb-2">
                <CardTitle className="text-sm font-medium">Tasks Completed</CardTitle>
                <CheckCircle2 className="h-4 w-4 text-green-500" />
              </CardHeader>
              <CardContent>
                <div className="text-2xl font-bold">{stats.tasksCompleted}</div>
                <p className="text-xs text-muted-foreground">+2 from yesterday</p>
              </CardContent>
            </Card>

            <Card>
              <CardHeader className="flex flex-row items-center justify-between pb-2">
                <CardTitle className="text-sm font-medium">In Progress</CardTitle>
                <Clock className="h-4 w-4 text-blue-500" />
              </CardHeader>
              <CardContent>
                <div className="text-2xl font-bold">{stats.tasksInProgress}</div>
                <p className="text-xs text-muted-foreground">-1 from yesterday</p>
              </CardContent>
            </Card>

            <Card>
              <CardHeader className="flex flex-row items-center justify-between pb-2">
                <CardTitle className="text-sm font-medium">Overdue</CardTitle>
                <AlertCircle className="h-4 w-4 text-red-500" />
              </CardHeader>
              <CardContent>
                <div className="text-2xl font-bold">{stats.tasksOverdue}</div>
                <p className="text-xs text-muted-foreground">Same as yesterday</p>
              </CardContent>
            </Card>

            <Card>
              <CardHeader className="flex flex-row items-center justify-between pb-2">
                <CardTitle className="text-sm font-medium">Upcoming Deadlines</CardTitle>
                <Calendar className="h-4 w-4 text-orange-500" />
              </CardHeader>
              <CardContent>
                <div className="text-2xl font-bold">{stats.upcomingDeadlines}</div>
                <p className="text-xs text-muted-foreground">Due this week</p>
              </CardContent>
            </Card>
          </div>

          <div className="grid grid-cols-1 md:grid-cols-3 gap-4">
            <Card className="md:col-span-2">
              <CardHeader>
                <CardTitle>Recent Activity</CardTitle>
                <CardDescription>Your recent actions across all workspaces</CardDescription>
              </CardHeader>
              <CardContent>
                <div className="space-y-4">
                  {recentActivity.map((activity) => (
                    <div key={activity.id} className="flex items-start gap-4">
                      <div className="w-2 h-2 mt-2 rounded-full bg-primary" />
                      <div>
                        <p className="text-sm">
                          You {activity.action}{" "}
                          <Link href="#" className="font-medium text-primary hover:underline">
                            {activity.task}
                          </Link>
                        </p>
                        <p className="text-xs text-muted-foreground">{activity.time}</p>
                      </div>
                    </div>
                  ))}
                </div>
              </CardContent>
            </Card>

            <Card>
              <CardHeader>
                <CardTitle>Productivity</CardTitle>
                <CardDescription>Your task completion rate</CardDescription>
              </CardHeader>
              <CardContent className="flex items-center justify-center p-6">
                <div className="flex flex-col items-center">
                  <BarChart2 className="h-12 w-12 text-primary mb-2" />
                  <div className="text-2xl font-bold">78%</div>
                  <p className="text-xs text-muted-foreground">+5% from last week</p>
                </div>
              </CardContent>
            </Card>
          </div>
        </TabsContent>

        <TabsContent value="my-tasks">
          <Card>
            <CardHeader>
              <CardTitle>My Tasks</CardTitle>
              <CardDescription>View and manage your assigned tasks</CardDescription>
            </CardHeader>
            <CardContent>
              <p>Task list content will go here</p>
            </CardContent>
          </Card>
        </TabsContent>

        <TabsContent value="calendar">
          <Card>
            <CardHeader>
              <CardTitle>Calendar</CardTitle>
              <CardDescription>View your schedule and upcoming deadlines</CardDescription>
            </CardHeader>
            <CardContent>
              <p>Calendar content will go here</p>
            </CardContent>
          </Card>
        </TabsContent>

        <TabsContent value="reports">
          <Card>
            <CardHeader>
              <CardTitle>Reports</CardTitle>
              <CardDescription>Analyze your productivity and team performance</CardDescription>
            </CardHeader>
            <CardContent>
              <p>Reports content will go here</p>
            </CardContent>
          </Card>
        </TabsContent>
      </Tabs>
    </div>
  )
}
