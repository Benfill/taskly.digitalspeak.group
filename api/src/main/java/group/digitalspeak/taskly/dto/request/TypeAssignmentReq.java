package group.digitalspeak.taskly.dto.request;

import java.util.UUID;

import lombok.Data;

@Data
public class TypeAssignmentReq {
	private UUID taskId;
	private UUID typeId;
}
