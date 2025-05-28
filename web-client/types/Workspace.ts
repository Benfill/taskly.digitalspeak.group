import { Space } from "./Space"

export interface Workspace {
  id: string
  name: string
  avatar: string
  description: string
  color: string
  spaces: Space[]
}