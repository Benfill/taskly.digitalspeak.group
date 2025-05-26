package group.digitalspeak.taskly.dto.request;

import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@AllArgsConstructor
@NoArgsConstructor
@Data
public class TaskTypeReq {
	@NotNull(message = "name is required")
	private String name;
	private String color;
	private Boolean isDefault;
}
