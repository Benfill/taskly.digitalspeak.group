import { BaseType } from "./BaseType"
import { Workspace } from "./Workspace"

export interface Space extends BaseType{
  name: string
  color: string
  isPrivate: boolean
  workspace: Workspace
}