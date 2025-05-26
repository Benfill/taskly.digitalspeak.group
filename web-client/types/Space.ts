import { Workspace } from "./Workspace"

export interface Space {
  id: string
  name: string
  color: string
  isPrivate: boolean
  workspace: Workspace
}