package group.digitalspeak.taskly.dto.response;

import java.time.LocalDateTime;
import java.util.List;

import group.digitalspeak.taskly.model.entity.Comment;
import group.digitalspeak.taskly.model.entity.CustomFieldValue;
import group.digitalspeak.taskly.model.entity.Status;
import group.digitalspeak.taskly.model.entity.Tag;
import group.digitalspeak.taskly.model.entity.Task;
import group.digitalspeak.taskly.model.entity.TaskList;
import group.digitalspeak.taskly.model.entity.TaskType;
import group.digitalspeak.taskly.model.entity.TimeTracking;
import group.digitalspeak.taskly.model.entity.User;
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
	private Status status;
	private TaskType type;
	private Priority priority;
	private LocalDateTime dueDate;
	private LocalDateTime startDate;
	private Long timeEstimate;
	private Boolean isPublic;
	private TaskList taskList;
	private Task parent;
	private List<Task> subtasks;
	private List<User> assignees;
	private List<Comment> comments;
	private List<TimeTracking> timeTrackings;
	private List<CustomFieldValue> customFieldValues;
	private List<Tag> tags;
}
