import { TaskList } from "./TaskList"

export interface Folder {
  id: string
  name: string
  isHidden: boolean
  spaceId: string
  lists: TaskList[]
  parentId: string | null
  subfolderIds: string[]
  settings: {
    collapsed?: boolean
  } | null
}