package group.digitalspeak.taskly.dto.response;

import java.util.List;
import java.util.Map;
import java.util.UUID; // Added for UUID workspaceId

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@AllArgsConstructor
@NoArgsConstructor
@Data
public class SpaceResp extends BaseDto {
	private String name;
	private String color;
	private Boolean isPrivate;
	private UUID workspaceId; // Changed from WorkspaceResp to UUID workspaceId
	private List<String> enabledFeatures;
	private Map<String, Object> settings;
	private List<TaskListResp> lists;
	private List<FolderResp> folders;
	private List<StatusResp> statuses;
	private List<CustomFieldResp> customFields;
}