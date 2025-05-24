package group.digitalspeak.taskly.dto.response;

import group.digitalspeak.taskly.model.entity.Space;
import group.digitalspeak.taskly.model.entity.TaskType;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@AllArgsConstructor
@NoArgsConstructor
@Data
public class StatusResp extends BaseDto {
	private String name;
	private String color;
	private Boolean isDefault;
	private Integer orderIndex;
	private TaskType type;
	private Space space;
}
