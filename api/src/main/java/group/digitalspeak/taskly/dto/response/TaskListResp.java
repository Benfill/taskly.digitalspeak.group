package group.digitalspeak.taskly.dto.response;

import java.util.List;
import java.util.Map;
import java.util.UUID; // Added for UUIDs

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@AllArgsConstructor
@NoArgsConstructor
@Data
public class TaskListResp extends BaseDto {
	private String name;
	private Boolean isFolder;
	private UUID spaceId; // Changed from SpaceResp to UUID spaceId to break cycle
	private UUID folderId; // Changed from FolderResp to UUID folderId to break cycle
	private List<TaskResp> tasks;
	private Map<String, Object> settings;
}
