import { Space } from "./Space"

export interface Workspace {
  id: string
  name: string
  color: string
  spaces: Space[]
}