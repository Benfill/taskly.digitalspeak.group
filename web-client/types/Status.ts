import { BaseType } from "./BaseType";
import { TaskTypeResp } from "./TaskType";

export interface Status extends BaseType {
  name?: string;
  color?: string;
  isDefault?: boolean;
  orderIndex?: number;
  type?: TaskTypeResp;
  spaceId?: string; // UUID as string
}
