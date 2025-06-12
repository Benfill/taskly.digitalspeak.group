import { BaseType } from "./BaseType"
import { Workspace } from "./Workspace"

export interface Space extends BaseType{
  folders: any
  lists: any
  name: string
  color: string
  isPrivate: boolean
  workspace: Workspace
}

export interface SpaceReq{
  name: string
  color: string
  isPrivate: boolean
  workspaceId: string
}