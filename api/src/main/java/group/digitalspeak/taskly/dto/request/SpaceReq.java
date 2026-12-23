package group.digitalspeak.taskly.dto.request;

import java.util.List;
import java.util.Map;
import java.util.UUID;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@AllArgsConstructor
@NoArgsConstructor
@Data
public class SpaceReq {
	@NotBlank(message = "name is required")
	@NotNull(message = "name is required")
	private String name;

	private String color;

	private Boolean isPrivate;

	@NotNull(message = "workspace id is required")
	private UUID workspaceId;

	private List<String> enabledFeatures;

	private Map<String, Object> settings;
}
