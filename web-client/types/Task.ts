import { Status } from "./Status"

export interface Task {
  id: string
  name: string
  description?: string
  status: Status
  priority: TaskPriority
  assigneeId?: string
  dueDate?: string
  spaceId: string
  parentTaskId?: string
  tags?: string[]
  timeEstimate?: number
  timeSpent?: number
}

export type TaskPriority = "URGENT" | "HIGH" | "NORMAL" | "LOW"
