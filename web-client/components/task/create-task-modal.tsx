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
import { CalendarIcon } from "lucide-react"
import { Task } from "@/types/Task"
import Loader from "../loader"
import { api } from "@/lib/api"

interface CreateTaskModalProps {
  isOpen: boolean
  onClose: () => void
  spaceId: string
  listId: string
}

export function CreateTaskModal({ isOpen, onClose, spaceId, listId }: CreateTaskModalProps) {
  const [task, setTask] = useState<Omit<Task, "id">>({
    name: "",
    description: "",
    status: "TO_DO",
    priority: "NORMAL",
    spaceId: spaceId,
    listId
  })
  const [selectedDate, setSelectedDate] = useState<Date | undefined>(undefined) // Changed type to Date | undefined
  const [isLoading, setIsLoading] = useState(false)

  // Mock users for assignee selection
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

  const handleSave = async () => { // Made handleSave async to await saveTask
    await saveTask(task) // Await the saveTask call
    onClose()
    // Reset form
    setTask({
      name: "",
      description: "",
      status: "TO_DO",
      priority: "NORMAL",
      spaceId: spaceId,
      listId
    })
    setSelectedDate(undefined) // Reset to undefined
  }

  const saveTask = async (taskToSave: Omit<Task, "id">) => { // Renamed parameter to avoid conflict
    setIsLoading(true)

    try {
      const resp = await api.createTask(taskToSave) // Use taskToSave
      console.log("Task created successfully:", resp)

    } catch (error) {
      console.error("Failed to create task:", error) // Log the error
    } finally {
      setIsLoading(false)
    }
  }

  // Loading state: Correctly return Loader if loading
  if (isLoading) {
    return <Loader/>
  }

  // Main component render
  return (
    <Dialog open={isOpen} onOpenChange={onClose}>
      <DialogContent>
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
            />
          </div>

          <div className="grid grid-cols-2 gap-4">
            <div>
              <label className="text-sm font-medium mb-2 block">Status</label>
              <Select value={task.status} onValueChange={(value) => handleChange("status", value)}>
                <SelectTrigger>
                  <SelectValue placeholder="Select status" />
                </SelectTrigger>
                <SelectContent>
                  <SelectItem value="TO_DO">To Do</SelectItem>
                  <SelectItem value="IN_PROGRESS">In Progress</SelectItem>
                  <SelectItem value="COMPLETE">Complete</SelectItem>
                  <SelectItem value="CANCELED">Canceled</SelectItem>
                </SelectContent>
              </Select>
            </div>

            <div>
              <label className="text-sm font-medium mb-2 block">Priority</label>
              <Select value={task.priority} onValueChange={(value) => handleChange("priority", value)}>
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
          </div>

          <div className="grid grid-cols-2 gap-4">
            <div>
              <label className="text-sm font-medium mb-2 block">Assignee</label>
              <Select value={task.assigneeId || ""} onValueChange={(value) => handleChange("assigneeId", value)}>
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
                    onSelect={(date) => {
                      setSelectedDate(date)
                      // Ensure date is not null before formatting
                      handleChange("dueDate", date ? format(date, "yyyy-MM-dd") : undefined)
                    }}
                    initialFocus
                  />
                </PopoverContent>
              </Popover>
            </div>
          </div>
        </div>

        <DialogFooter>
          <Button variant="outline" onClick={onClose}>
            Cancel
          </Button>
          <Button onClick={handleSave} disabled={!task.name}>
            Create Task
          </Button>
        </DialogFooter>
      </DialogContent>
    </Dialog>
  )
}
