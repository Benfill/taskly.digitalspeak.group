package group.digitalspeak.taskly.dto.request;

import java.util.Map;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@AllArgsConstructor
@NoArgsConstructor
@Data
public class WorkspaceReq {
	@NotBlank(message = "name is required")
	@NotNull(message = "name is required")
	private String name;
	private String description;
	private String color;
	private String avatar;
	private Map<String, Object> settings;
}
