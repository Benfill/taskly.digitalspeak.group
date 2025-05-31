import { BaseType } from "./BaseType";

export interface TaskTypeResp extends BaseType {
  name: string;
  color?: string;
  isDefault?: boolean;
}
