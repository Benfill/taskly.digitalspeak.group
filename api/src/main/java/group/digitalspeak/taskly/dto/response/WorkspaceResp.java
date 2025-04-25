package group.digitalspeak.taskly.dto.response;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import group.digitalspeak.taskly.model.entity.Space;
import group.digitalspeak.taskly.model.entity.WorkspaceMember;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@AllArgsConstructor
@NoArgsConstructor
@Data
public class WorkspaceResp {
	private UUID id;
	private String name;
	private String color;
	private String avatar;
	private String description;
	private Map<String, Object> settings;
	private List<Space> spaces;
	private List<WorkspaceMember> members;
	private UUID creatorId;
	private LocalDateTime createdAt;
	private LocalDateTime updatedAt;
}
