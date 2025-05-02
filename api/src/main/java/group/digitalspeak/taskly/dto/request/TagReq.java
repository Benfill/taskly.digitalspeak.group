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
public class TagReq {
	@NotBlank(message = "name is required")
	@NotNull(message = "name is required")
	private String name;
	private String color;

	@NotBlank(message = "space id is required")
	@NotNull(message = "space id is required")
	private UUID spaceId;
}
