package group.digitalspeak.taskly.dto.response;

import java.time.LocalDateTime;
import java.util.UUID; // Added for UUID workspaceId

import group.digitalspeak.taskly.dto.auth.UserResponseDTO;
import group.digitalspeak.taskly.model.entity.enums.WorkspaceRole;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@AllArgsConstructor
@NoArgsConstructor
@Data
public class WorkspaceMemberResp extends BaseDto {
	private UserResponseDTO user;
	private UUID workspaceId; // Changed from WorkspaceResp to UUID workspaceId to break cycle
	private WorkspaceRole role;
	private LocalDateTime joinedAt;
}