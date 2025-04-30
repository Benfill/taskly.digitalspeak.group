package group.digitalspeak.taskly.dto.response;

import java.util.List;
import java.util.Map;

import group.digitalspeak.taskly.model.entity.Folder;
import group.digitalspeak.taskly.model.entity.Space;
import group.digitalspeak.taskly.model.entity.Task;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@AllArgsConstructor
@NoArgsConstructor
@Data
public class TaskListResp extends BaseDto {
	private String name;
	private Boolean isFolder;
	private Space space;
	private Folder folder;
	private List<Task> tasks;
	private Map<String, Object> settings;
}
