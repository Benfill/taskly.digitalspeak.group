package group.digitalspeak.taskly.dto.request;

import java.util.List;
import java.util.UUID;

import lombok.Data;

@Data
public class StatusAssignmentReq {
	private UUID spaceId;
	private List<UUID> statusIds;
}
