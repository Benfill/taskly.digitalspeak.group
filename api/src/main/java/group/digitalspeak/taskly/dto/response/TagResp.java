package group.digitalspeak.taskly.dto.response;

import group.digitalspeak.taskly.model.entity.Space;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@AllArgsConstructor
@NoArgsConstructor
@Data

public class TagResp extends BaseDto {
	private String name;
	private String color;
	private Space space;
}
