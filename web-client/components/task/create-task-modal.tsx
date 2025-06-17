"use client"

import { useState } from "react"
import { Dialog, DialogContent, DialogHeader, DialogTitle, DialogFooter } from "@/components/ui/dialog"
import { Button } from "@/components/ui/button"
import { Input } from "@/components/ui/input"
import { Textarea } from "@/components/ui/textarea"
import { Select, SelectContent, SelectItem, SelectTrigger, SelectValue } from "@/components/ui/select"
import { Calendar } from "@/components/ui/calendar"
import { Popover, PopoverContent, PopoverTrigger } from "@/components/ui/popover"
import { format } from "date-fns"
import { CalendarIcon, Plus } from "lucide-react"
import { Task, TaskPriority } from "@/types/Task"
import { Status } from "@/types/Status"
import Loader from "../loader"
import { api } from "@/lib/api"
import { TaskTypeResp } from "@/types/TaskType"
import { useSpace } from "@/lib/SpaceContext"
import { useTaskListActions, useTaskManagement } from "@/lib/taskContext"

interface CreateTaskModalProps {
  isOpen: boolean
  spaceId: string
  listId: string
  statuses: Status[]
  taskTypes: TaskTypeResp[],
}

export function CreateTaskModal({ 
  spaceId, 
  listId,
  statuses,
  taskTypes,
}: CreateTaskModalProps) {
  const [task, setTask] = useState<Omit<Task, "id">>({
    name: "",
    description: "",
    status: statuses.find(s => s.isDefault)?.id || "",
    priority: "NORMAL",
    spaceId: spaceId,
    listId: listId,
    timeEstimate: undefined,
    timeSpent: undefined,
    tags: [],
    parentTaskId: undefined
  })

  const [selectedDate, setSelectedDate] = useState<Date | undefined>(undefined)
  const [isLoading, setIsLoading] = useState(false)
  const [newTag, setNewTag] = useState("")
  const [showTagInput, setShowTagInput] = useState(false)
  const { isTaskModalOpen, toggleTaskModal } = useTaskManagement();

  const users = [
    { id: "user1", name: "John Doe" },
    { id: "user2", name: "Jane Smith" },
    { id: "user3", name: "Alex Johnson" },
  ]

  const handleChange = (field: keyof Omit<Task, "id">, value: any) => {
    setTask({
      ...task,
      [field]: value,
    })
  }

  const handleAddTag = () => {
    if (newTag.trim() && !task.tags?.includes(newTag.trim())) {
      handleChange("tags", [...(task.tags || []), newTag.trim()])
      setNewTag("")
      setShowTagInput(false)
    }
  }

  const handleRemoveTag = (tagToRemove: string) => {
    handleChange("tags", task.tags?.filter(tag => tag !== tagToRemove) || [])
  }

  const handleSave = async () => {
    setIsLoading(true)
    try {
      await api.createTask({
        ...task,
        dueDate: selectedDate ? format(selectedDate, "yyyy-MM-dd") : undefined
      })
      // Reset form
      setTask({
        name: "",
        description: "",
        status: statuses.find(s => s.isDefault)?.id || "",
        priority: "NORMAL",
        spaceId: spaceId,
        listId: listId
      })
      setSelectedDate(undefined)
      toggleTaskModal()
    } catch (error) {
      console.error("Failed to create task:", error)
    } finally {
      setIsLoading(false)
    }
  }

  if (isLoading) {
    return <Loader/>
  }

  return (
    <Dialog open={isTaskModalOpen} onOpenChange={toggleTaskModal}>
      <DialogContent className="max-w-2xl">
        <DialogHeader>
          <DialogTitle>Create New Task</DialogTitle>
        </DialogHeader>

        <div className="space-y-4">
          <div>
            <label className="text-sm font-medium mb-2 block">Task Name</label>
            <Input
              value={task.name}
              onChange={(e) => handleChange("name", e.target.value)}
              placeholder="Enter task name"
            />
          </div>

          <div>
            <label className="text-sm font-medium mb-2 block">Description</label>
            <Textarea
              value={task.description || ""}
              onChange={(e) => handleChange("description", e.target.value)}
              placeholder="Add a description..."
              rows={3}
            />
          </div>

          <div className="grid grid-cols-2 gap-4">
            <div>
              <label className="text-sm font-medium mb-2 block">Status</label>
              <Select 
                value={task.status} 
                onValueChange={(value) => handleChange("status", value)}
              >
                <SelectTrigger>
                  <SelectValue placeholder="Select status" />
                </SelectTrigger>
                <SelectContent>
                  {statuses.map((status) => (
                    <SelectItem key={status.id} value={status.id}>
                      <div className="flex items-center">
                        {status.color && (
                          <span 
                            className="w-3 h-3 rounded-full mr-2" 
                            style={{ backgroundColor: status.color }}
                          />
                        )}
                        {status.name}
                      </div>
                    </SelectItem>
                  ))}
                </SelectContent>
              </Select>
            </div>
{/* 
            <div>
              <label className="text-sm font-medium mb-2 block">Task Type</label>
              <Select 
                value={currentTaskList} 
                onValueChange={(value) => handleChange("type", value)}
              >
                <SelectTrigger>
                  <SelectValue placeholder="Select type" />
                </SelectTrigger>
                <SelectContent>
                  {taskTypes.map((type) => (
                    <SelectItem key={type.id} value={type.id}>
                      <div className="flex items-center">
                        {type.color && (
                          <span 
                            className="w-3 h-3 rounded-full mr-2" 
                            style={{ backgroundColor: type.color }}
                          />
                        )}
                        {type.name}
                      </div>
                    </SelectItem>
                  ))}
                </SelectContent>
              </Select>
            </div> */}
          </div>

          <div className="grid grid-cols-2 gap-4">
            <div>
              <label className="text-sm font-medium mb-2 block">Priority</label>
              <Select 
                value={task.priority} 
                onValueChange={(value: TaskPriority) => handleChange("priority", value)}
              >
                <SelectTrigger>
                  <SelectValue placeholder="Select priority" />
                </SelectTrigger>
                <SelectContent>
                  <SelectItem value="URGENT">Urgent</SelectItem>
                  <SelectItem value="HIGH">High</SelectItem>
                  <SelectItem value="NORMAL">Normal</SelectItem>
                  <SelectItem value="LOW">Low</SelectItem>
                </SelectContent>
              </Select>
            </div>

            <div>
              <label className="text-sm font-medium mb-2 block">Assignee</label>
              <Select 
                value={task.assigneeId || ""} 
                onValueChange={(value) => handleChange("assigneeId", value)}
              >
                <SelectTrigger>
                  <SelectValue placeholder="Assign to..." />
                </SelectTrigger>
                <SelectContent>
                  {users.map((user) => (
                    <SelectItem key={user.id} value={user.id}>
                      {user.name}
                    </SelectItem>
                  ))}
                </SelectContent>
              </Select>
            </div>
          </div>

          <div className="grid grid-cols-2 gap-4">
            <div>
              <label className="text-sm font-medium mb-2 block">Due Date</label>
              <Popover>
                <PopoverTrigger asChild>
                  <Button variant="outline" className="w-full justify-start text-left font-normal">
                    <CalendarIcon className="mr-2 h-4 w-4" />
                    {selectedDate ? format(selectedDate, "PPP") : <span>Pick a date</span>}
                  </Button>
                </PopoverTrigger>
                <PopoverContent className="w-auto p-0">
                  <Calendar
                    mode="single"
                    selected={selectedDate}
                    onSelect={setSelectedDate}
                    initialFocus
                  />
                </PopoverContent>
              </Popover>
            </div>

            <div>
              <label className="text-sm font-medium mb-2 block">Time Estimate (hours)</label>
              <Input
                type="number"
                value={task.timeEstimate || ""}
                onChange={(e) => handleChange("timeEstimate", e.target.value ? parseFloat(e.target.value) : undefined)}
                placeholder="Estimated time"
              />
            </div>
          </div>

          <div>
            <label className="text-sm font-medium mb-2 block">Tags</label>
            <div className="flex flex-wrap gap-2 mb-2">
              {task.tags?.map((tag) => (
                <div key={tag} className="flex items-center bg-gray-100 px-2 py-1 rounded text-sm">
                  {tag}
                  <button 
                    onClick={() => handleRemoveTag(tag)}
                    className="ml-1 text-gray-500 hover:text-gray-700"
                  >
                    ×
                  </button>
                </div>
              ))}
            </div>
            {showTagInput ? (
              <div className="flex gap-2">
                <Input
                  value={newTag}
                  onChange={(e) => setNewTag(e.target.value)}
                  placeholder="Add tag"
                  className="flex-1"
                  onKeyDown={(e) => e.key === 'Enter' && handleAddTag()}
                />
                <Button size="sm" onClick={handleAddTag}>
                  Add
                </Button>
              </div>
            ) : (
              <Button 
                variant="outline" 
                size="sm" 
                onClick={() => setShowTagInput(true)}
                className="flex items-center gap-1"
              >
                <Plus className="h-3 w-3" />
                Add Tag
              </Button>
            )}
          </div>
        </div>

        <DialogFooter>
          <Button variant="outline" onClick={toggleTaskModal}>
            Cancel
          </Button>
          <Button onClick={handleSave} disabled={!task.name || !task.status}>
            Create Task
          </Button>
        </DialogFooter>
      </DialogContent>
    </Dialog>
  )
}