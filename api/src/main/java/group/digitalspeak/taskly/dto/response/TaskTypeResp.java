package group.digitalspeak.taskly.dto.response;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@AllArgsConstructor
@NoArgsConstructor
@Data
public class TaskTypeResp extends BaseDto {
	@NotBlank(message = "name is required")
	@NotNull(message = "name is required")
	private String name;

	private String color;

	private Boolean isDefault;
}
