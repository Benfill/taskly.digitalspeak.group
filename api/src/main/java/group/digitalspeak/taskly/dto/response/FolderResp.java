package group.digitalspeak.taskly.dto.response;

import java.util.List;
import java.util.Map;

import group.digitalspeak.taskly.model.entity.Folder;
import group.digitalspeak.taskly.model.entity.Space;
import group.digitalspeak.taskly.model.entity.TaskList;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@AllArgsConstructor
@NoArgsConstructor
@Data
public class FolderResp extends BaseDto {
	private String name;
	private Boolean isHidden;
	private Space space;
	private List<TaskList> lists;
	private Map<String, Object> settings;
	private Folder parent;
	private List<Folder> subfolders;
}
