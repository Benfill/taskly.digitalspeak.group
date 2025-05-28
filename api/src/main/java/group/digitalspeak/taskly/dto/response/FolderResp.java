package group.digitalspeak.taskly.dto.response;

import java.util.List;
import java.util.Map;
import java.util.UUID; // Added for UUID parentId/subfolderIds

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@AllArgsConstructor
@NoArgsConstructor
@Data
public class FolderResp extends BaseDto {
	private String name;
	private Boolean isHidden;
	private UUID spaceId; // Changed from SpaceResp to UUID spaceId to break cycle
	private List<TaskListResp> lists;
	private UUID parentId; // Changed from FolderResp to UUID parentId to break self-referencing cycle
	private List<UUID> subfolderIds; // Changed from List<FolderResp> to List<UUID> to break self-referencing cycle
	private Map<String, Object> settings;
}