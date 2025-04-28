package group.digitalspeak.taskly.dto.request;

import java.util.List;
import java.util.Map;

import group.digitalspeak.taskly.model.entity.CustomField;
import group.digitalspeak.taskly.model.entity.Folder;
import group.digitalspeak.taskly.model.entity.Status;
import group.digitalspeak.taskly.model.entity.TaskList;
import group.digitalspeak.taskly.model.entity.Workspace;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@AllArgsConstructor
@NoArgsConstructor
@Data
public class SpaceReq {
	@NotBlank(message = "name is required")
	@NotNull(message = "name is required")
	private String name;

	private String color;

	private Boolean isPrivate;

	private Workspace workspace;

	private List<String> enabledFeatures;

	private Map<String, Object> settings;

	private List<TaskList> lists;

	private List<Folder> folders;

	private List<Status> statuses;

	private List<CustomField> customFields;
}
