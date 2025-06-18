"use client"

import { useEffect, useState } from "react"
import { Button } from "@/components/ui/button"
import { Input } from "@/components/ui/input"
import { Textarea } from "@/components/ui/textarea"
import { Select, SelectContent, SelectItem, SelectTrigger, SelectValue } from "@/components/ui/select"
import { Calendar } from "@/components/ui/calendar"
import { Popover, PopoverContent, PopoverTrigger } from "@/components/ui/popover"
import { Badge } from "@/components/ui/badge"
import { format } from "date-fns"
import { 
  CalendarIcon, 
  Plus, 
  Members, 
  Flag, 
  X,
  Paperclip,
  Bell,
  LayoutTemplateIcon as Template,
  ChevronDown
} from "lucide-react"
import { Task, TaskPriority } from "@/types/Task"
import { Status } from "@/types/Status"
import { api } from "@/lib/api"
import { TaskTypeResp } from "@/types/TaskType"
import { useTaskActions, useTaskListActions, useTaskManagement } from "@/lib/taskContext"
import { useWorkspaceActions, WorkspaceProvider } from "@/lib/workspaceContext"
import { WorkspaceMember } from "@/types/Workspace"

interface QuickTaskCreatorProps {
  spaceId: string
  listId: string
  statuses: Status[]
  taskTypes: TaskTypeResp[]
  onClose?: () => void
}

export function CreateTaskModal({ 
  spaceId, 
  listId,
  statuses,
  taskTypes,
  onClose
}: QuickTaskCreatorProps) {
  const [task, setTask] = useState<Omit<Task, "id">>({
    name: "",
    description: "",
    status: "TO DO", // Default status
    priority: "NORMAL",
    spaceId: spaceId,
    listId: listId,
    timeEstimate: undefined,
    timeSpent: undefined,
    tags: [],
    parentTaskId: undefined
  })

  const [selectedDate, setSelectedDate] = useState<Date | undefined>(undefined)
    const [members, setMemebers] = useState<WorkspaceMember[]>([])
  const [isLoading, setIsLoading] = useState(false)
  const [showDescription, setShowDescription] = useState(false)
  const [showAI, setShowAI] = useState(false)
  const [activeTab, setActiveTab] = useState<'Task' |'Task List' | 'Folder' | 'Status'>('Task')
  const { createTask } = useTaskActions();
  const { currentTaskList } = useTaskListActions();
  const { getWorkspaceMembers, currentWorkspaceId } = useWorkspaceActions()

  

  useEffect(() =>  {
    const fetchMembers = async () => {
      try {
        const data = await getWorkspaceMembers(currentWorkspaceId!)
        setMemebers(data)
      } catch (error) {
        console.error
      }
    }
    fetchMembers();
  },[currentWorkspaceId])

  const handleChange = (field: keyof Omit<Task, "id">, value: any) => {
    setTask({
      ...task,
      [field]: value,
    })
  }

  const handleSave = async () => {
    if (!task.name.trim()) return
    
    setIsLoading(true)
    try {
      await createTask({
        ...task,
        dueDate: selectedDate ? format(selectedDate, "yyyy-MM-dd") : undefined,
      }, currentTaskList?.id!)
      
      // Reset form
      setTask({
        name: "",
        description: "",
        status: "TO DO",
        priority: "NORMAL",
        spaceId: spaceId,
        listId: listId,
        timeEstimate: undefined,
        timeSpent: undefined,
        tags: [],
        parentTaskId: undefined
      })
      setSelectedDate(undefined)
      setShowDescription(false)
      setShowAI(false)
      onClose?.()
    } catch (error) {
      console.error("Failed to create task:", error)
    } finally {
      setIsLoading(false)
    }
  }

  const tabs = ['Task', 'Task List', 'Folder', 'Status'] as const

  return (
    <div className="fixed inset-0 bg-black/50 backdrop-blur-sm flex items-center justify-center p-4 z-50">
      <div className="bg-white border rounded-lg shadow-lg w-full max-w-2xl max-h-[90vh] overflow-hidden">
        {/* Header with tabs */}
        <div className="flex items-center border-b">
          {tabs.map((tab) => (
            <button
              key={tab}
              onClick={() => setActiveTab(tab)}
              className={`px-4 py-3 text-sm font-medium border-b-2 transition-colors ${
                activeTab === tab
                  ? 'border-blue-500 text-blue-600 bg-blue-50'
                  : 'border-transparent text-gray-500 hover:text-gray-700'
              }`}
            >
              {tab}
            </button>
          ))}
          <div className="ml-auto flex items-center px-4">
            <Button variant="ghost" size="sm" onClick={onClose}>
              <X className="h-4 w-4" />
            </Button>
          </div>
        </div>

        {/* Task Content */}
        <div className="p-4 space-y-4">
          {/* User selector */}
          <div className="flex items-center gap-2 text-sm text-gray-600">
            <Select defaultValue="user1">
              <SelectTrigger className="w-auto border-none shadow-none p-0 h-auto">
                <div className="flex items-center gap-2">
                  <div className="w-6 h-6 bg-blue-500 rounded-full flex items-center justify-center text-white text-xs font-medium">
                    AB
                  </div>
                  <span>Anas Benfill</span>
                  <ChevronDown className="h-3 w-3" />
                </div>
              </SelectTrigger>
              <SelectContent>
                {members.map((m)=> (
                  <SelectItem key={m.user.id} value={m.user.id}>
                    <div className="flex items-center gap-2">
                      <div className="w-6 h-6 bg-blue-500 rounded-full flex items-center justify-center text-white text-xs font-medium">
                        <img src={m.user.profilePicture ? m.user.profilePicture :  "/default-user.png"} alt="" />
                      </div>
                      {m.user.fullName}
                    </div>
                  </SelectItem>
                ))}
              </SelectContent>
            </Select>
            <span className="text-gray-400">•</span>
            <Select defaultValue="Task">
              <SelectTrigger className="w-auto border-none shadow-none p-0 h-auto">
                <div className="flex items-center gap-1">
                  <span>Task</span>
                  <ChevronDown className="h-3 w-3" />
                </div>
              </SelectTrigger>
              <SelectContent>
                <SelectItem value="Task">Task</SelectItem>
                <SelectItem value="Subtask">Subtask</SelectItem>
                <SelectItem value="Epic">Epic</SelectItem>
              </SelectContent>
            </Select>
          </div>

          {/* Task name input */}
          <div>
            <Input
              value={task.name}
              onChange={(e) => handleChange("name", e.target.value)}
              placeholder="Task Name or type '/' for commands"
              className="text-lg border-none shadow-none px-0 placeholder:text-gray-400 focus-visible:ring-0"
            />
          </div>

          {/* Description section */}
          {showDescription && (
            <div>
              <Textarea
                value={task.description || ""}
                onChange={(e) => handleChange("description", e.target.value)}
                placeholder="Add description"
                className="min-h-[80px] border-none shadow-none px-0 resize-none focus-visible:ring-0"
              />
            </div>
          )}

          {/* AI Writing assistant */}
          {showAI && (
            <div className="flex items-center gap-2 p-2 bg-purple-50 rounded-lg">
              <div className="w-6 h-6 bg-gradient-to-r from-purple-500 to-pink-500 rounded flex items-center justify-center">
                <span className="text-white text-xs">✨</span>
              </div>
              <span className="text-sm text-purple-700">Write with AI</span>
            </div>
          )}

          {/* Action buttons row */}
          <div className="flex items-center gap-2">
            <Button
              variant="outline"
              size="sm"
              onClick={() => setShowDescription(!showDescription)}
              className="flex items-center gap-1 text-gray-600"
            >
              📝 Add description
            </Button>
            
            <Button
              variant="outline"
              size="sm"
              onClick={() => setShowAI(!showAI)}
              className="flex items-center gap-1 text-purple-600"
            >
              ✨ Write with AI
            </Button>
          </div>

          {/* Quick action buttons */}
          <div className="flex items-center gap-2 pt-2">
            <Badge 
              variant="secondary" 
              className="bg-orange-100 text-orange-700 hover:bg-orange-200 cursor-pointer"
            >
              TO DO
            </Badge>

            <Popover>
              <PopoverTrigger asChild>
                <Button variant="ghost" size="sm" className="flex items-center gap-1 text-gray-600">
                  <Members className="h-4 w-4" />
                  Assignee
                </Button>
              </PopoverTrigger>
              <PopoverContent className="w-48 p-2">
                {members.map((user) => (
                  <div 
                    key={user.id}
                    className="flex items-center gap-2 p-2 hover:bg-gray-50 rounded cursor-pointer"
                    onClick={() => handleChange("assigneeId", user.id)}
                  >
                    <div className="w-6 h-6 bg-blue-500 rounded-full flex items-center justify-center text-white text-xs font-medium">
                      {user.avatar}
                    </div>
                    {user.name}
                  </div>
                ))}
              </PopoverContent>
            </Popover>

            <Popover>
              <PopoverTrigger asChild>
                <Button variant="ghost" size="sm" className="flex items-center gap-1 text-gray-600">
                  <CalendarIcon className="h-4 w-4" />
                  Due date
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

            <Select value={task.priority} onValueChange={(value: TaskPriority) => handleChange("priority", value)}>
              <SelectTrigger className="w-auto border-none shadow-none">
                <div className="flex items-center gap-1 text-gray-600">
                  <Flag className="h-4 w-4" />
                  <span>Priority</span>
                </div>
              </SelectTrigger>
              <SelectContent>
                <SelectItem value="URGENT">🔴 Urgent</SelectItem>
                <SelectItem value="HIGH">🟡 High</SelectItem>
                <SelectItem value="NORMAL">🟢 Normal</SelectItem>
                <SelectItem value="LOW">🔵 Low</SelectItem>
              </SelectContent>
            </Select>

            <Button variant="ghost" size="sm" className="text-gray-400">
              •••
            </Button>
          </div>
        </div>

        {/* Footer */}
        <div className="flex items-center justify-between p-4 border-t bg-gray-50">
          <div className="flex items-center gap-2">
            <Button variant="ghost" size="sm" className="flex items-center gap-1 text-gray-600">
              <Template className="h-4 w-4" />
              Templates
            </Button>
          </div>

          <div className="flex items-center gap-2">
            <Button variant="ghost" size="sm">
              <Paperclip className="h-4 w-4" />
            </Button>
            <Button variant="ghost" size="sm">
              <Bell className="h-4 w-4" />
            </Button>
            <Button 
              onClick={handleSave}
              disabled={!task.name.trim() || isLoading}
              className="bg-black text-white hover:bg-gray-800"
            >
              {isLoading ? "Creating..." : "Create Task"}
            </Button>
          </div>
        </div>
      </div>
    </div>
  )
}