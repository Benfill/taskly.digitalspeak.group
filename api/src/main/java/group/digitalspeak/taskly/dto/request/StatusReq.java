package group.digitalspeak.taskly.dto.request;

import java.util.UUID;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@AllArgsConstructor
@NoArgsConstructor
@Data
public class StatusReq {
	@NotBlank(message = "name is required")
	@NotNull(message = "name is required")
	private String name;
	private String color;
	private Boolean isDefault;
	private Integer orderIndex;
	private UUID typeId;
	private UUID spaceId;
}
