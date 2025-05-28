package group.digitalspeak.taskly.dto.response;

import java.util.List;
import java.util.Map;
import java.util.UUID;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@AllArgsConstructor
@NoArgsConstructor
@Data
public class WorkspaceResp extends BaseDto {
	private String name;
	private String color;
	private String avatar;
	private String description;
	private Map<String, Object> settings;
	private List<SpaceResp> spaces; // Changed from List<Space> to List<SpaceResp>
	private List<WorkspaceMemberResp> members; // Changed from List<WorkspaceMember> to List<WorkspaceMemberResp>
	private UUID creatorId;
}