import { BaseType } from "./BaseType";
import { Task } from "./Task";

export interface TaskList extends BaseType {
  name: string;
  isFolder: boolean;
  spaceId: string; // UUID maps to string
  folderId?: string; // UUID maps to string, nullable as it might not be in a folder
  tasks: Task[]; // You should define a proper Task interface here
  settings: { [key: string]: any }; // Map in Java maps to an object with string keys
}