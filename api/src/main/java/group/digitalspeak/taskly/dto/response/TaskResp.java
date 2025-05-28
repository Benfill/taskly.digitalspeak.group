package group.digitalspeak.taskly.dto.response;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID; // Added for UUIDs

import group.digitalspeak.taskly.dto.auth.UserResponseDTO;
import group.digitalspeak.taskly.model.entity.enums.Priority;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@AllArgsConstructor
@NoArgsConstructor
@Data
public class TaskResp extends BaseDto {
	private String name;
	private String description;
	private StatusResp status;
	private TaskTypeResp type;
	private Priority priority;
	private LocalDateTime dueDate;
	private LocalDateTime startDate;
	private Long timeEstimate;
	private Boolean isPublic;
	private UUID taskListId; // Changed from TaskListResp to UUID taskListId
	private UUID parentId; // Changed from TaskResp to UUID parentId
	private List<UUID> subtaskIds; // Changed from List<TaskResp> to List<UUID>
	private List<UserResponseDTO> assignees;
	private List<CommentResp> comments;
	private List<TimeTrackingResp> timeTrackings;
	private List<CustomFieldValueResp> customFieldValues;
	private List<TagResp> tags;
}