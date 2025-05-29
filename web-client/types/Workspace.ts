import { BaseType } from "./BaseType"
import { Space } from "./Space"

export interface Workspace extends BaseType {
  name: string
  avatar: string
  description: string
  color: string
  spaces: Space[]
}