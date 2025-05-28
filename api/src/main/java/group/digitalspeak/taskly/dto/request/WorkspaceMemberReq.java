package group.digitalspeak.taskly.dto.request;

import java.util.UUID;

import group.digitalspeak.taskly.model.entity.enums.WorkspaceRole;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@AllArgsConstructor
@NoArgsConstructor
@Data
public class WorkspaceMemberReq {
	private UUID userId;
	private UUID workspaceId;
	private WorkspaceRole role;
}
