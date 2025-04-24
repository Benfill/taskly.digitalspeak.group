package group.digitalspeak.taskly.dto.response;

import java.util.List;
import java.util.Map;

import group.digitalspeak.taskly.model.entity.Space;
import group.digitalspeak.taskly.model.entity.WorkspaceMember;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@AllArgsConstructor
@NoArgsConstructor
@Data
public class WorkspaceResp {
	private String name;
	private String color;
	private String avatar;
	private Map<String, Object> settings;
	private List<Space> spaces;
	private List<WorkspaceMember> members;

}
