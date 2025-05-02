package group.digitalspeak.taskly.dto.request;

import java.time.LocalDateTime;
import java.util.UUID;

import group.digitalspeak.taskly.model.entity.Status;
import group.digitalspeak.taskly.model.entity.enums.Priority;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@AllArgsConstructor
@NoArgsConstructor
@Data
public class TaskReq {
	@NotBlank(message = "name is required")
	@NotNull(message = "name is required")
	private String name;
	private String description;
	private Status status;
	private Priority priority;
	private LocalDateTime dueDate;
	private LocalDateTime startDate;
	private Long timeEstimate;
	private Boolean isPublic;
	private UUID taskListId;
	private UUID parentId;

}
