import { BaseType } from "./BaseType"
import { Status } from "./Status"

export interface Task extends BaseType {
  listId: string
  name: string
  description?: string
  status: Status | any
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
