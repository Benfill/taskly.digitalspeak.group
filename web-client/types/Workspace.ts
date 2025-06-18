import { BaseType } from "./BaseType"
import { Space } from "./Space"
import { User } from "./User"

export interface Workspace extends BaseType {
  name: string
  avatar: string
  description: string
  color: string
  spaces: Space[]
}

export interface WorkspaceMember extends BaseType {
 user: User;
  workspace: Workspace;
  role: WorkspaceRole;
  joinedAt: Date;
}

export enum WorkspaceRole {
  ADMIN = "ADMIN",
  MEMBER = "MEMBER",
  VIEWER = "VIEWER",
  DEVELOPPER = "DEVELOPPER",
}