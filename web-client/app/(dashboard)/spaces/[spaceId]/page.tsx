"use client"

// Removed all common imports, states, and helper functions, as they are now in the layout.
import { Card, CardContent, CardHeader } from "@/components/ui/card"
import { Badge } from "@/components/ui/badge"
import { List as ListIcon } from "lucide-react"
import Link from "next/link"

import { Space } from "@/types/Space"
import { TaskList } from "@/types/TaskList"
import { Task } from "@/types/Task"
import { useEffect, useState } from "react"
import { api } from "@/lib/api"

interface SpacePageProps {
  params: {
    spaceId: string
  }
}

export default function SpacePage({ params }: SpacePageProps) {
  const { spaceId } = params;
  const [isLoading, setIsLoading] = useState(true)
  const [space, setSpace] = useState<Space | null>(null)
    const [tasks, setTasks] = useState<Task[]>([])

    useEffect(() => {
      const fetchData = async () => {
        if (!spaceId ) return
        
        try {
          setIsLoading(true)
          
          // Fetch space details
          const spaceResponse = await api.getSpace(spaceId)
          setSpace(spaceResponse)

            const tasksResponse = await api.getTasks(spaceId)
            const filteredTasks = tasksResponse.filter((task) => task.spaceId === spaceId)
            setTasks(filteredTasks)
          
        } catch (error) {
          console.error("Failed to fetch data:", error)
        } finally {
          setIsLoading(false)
        }
      }
  
      fetchData()
    }, [spaceId])


  // Helper functions from the layout for tasks context
  const getSpaceTaskLists = (): TaskList[] => {
    return space?.lists || []
  }

  // Helper function to count tasks per list
  const getTasksCountForList = (listId: string) => {
    return tasks.filter(task => task.listId === listId).length
  }

  if (!space) {
    // This case should ideally be handled by the layout's error state,
    // but kept here for robustness in case layout doesn't catch it.
    return (
      <div className="space-y-6">
        <div className="text-center py-12">
          <ListIcon className="mx-auto h-12 w-12 text-gray-400" />
          <h3 className="mt-2 text-lg font-medium text-gray-900">Space data not available</h3>
          <p className="mt-1 text-sm text-gray-500">Please try again later.</p>
        </div>
      </div>
    )
  }

  return (
    // The main div and top sections are now handled by the layout.
    // This page only renders the unique content for the space overview.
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
              const taskCount = getTasksCountForList(taskList.id)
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
  )
}
