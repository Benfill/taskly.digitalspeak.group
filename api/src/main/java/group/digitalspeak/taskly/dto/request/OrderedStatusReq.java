package group.digitalspeak.taskly.dto.request;

import java.util.List;
import java.util.UUID;

import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@AllArgsConstructor
@NoArgsConstructor
@Data
public class OrderedStatusReq {
	@NotNull(message = "ordered status list ids is required")
	private List<UUID> orderedStatusIds;
}
