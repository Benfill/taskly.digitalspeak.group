package group.digitalspeak.taskly.mapper;

import org.mapstruct.NullValuePropertyMappingStrategy;
import org.mapstruct.MappingTarget;
import org.mapstruct.BeanMapping;
import java.util.List;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.springframework.beans.factory.annotation.Autowired;

import group.digitalspeak.taskly.dto.request.TaskReq;
import group.digitalspeak.taskly.dto.response.TaskResp;
import group.digitalspeak.taskly.model.entity.Task;

@Mapper(componentModel = "spring", uses = { StatusMapper.class, TaskTypeMapper.class, UserMapper.class,
		CommentMapper.class, TimeTrackingMapper.class, CustomFieldValueMapper.class, TagMapper.class }) // Removed
																										// TaskListMapper
public abstract class TaskMapper { // Changed to abstract class

	@Autowired
	protected StatusMapper statusMapper;
	@Autowired
	protected TaskTypeMapper taskTypeMapper;
	@Autowired
	protected UserMapper userMapper;
	@Autowired
	protected CommentMapper commentMapper;
	@Autowired
	protected TimeTrackingMapper timeTrackingMapper;
	@Autowired
	protected CustomFieldValueMapper customFieldValuesMapper;
	@Autowired
	protected TagMapper tagMapper;

	@Mapping(target = "id", source = "entity.id")
	@Mapping(target = "createdAt", source = "entity.createdAt")
	@Mapping(target = "updatedAt", source = "entity.updatedAt")
	@Mapping(target = "status", source = "entity.status")
	@Mapping(target = "type", source = "entity.type")
	@Mapping(target = "taskListId", source = "entity.taskList.id") // Map to ID
	@Mapping(target = "parentId", source = "entity.parent.id") // Map to ID
	// Use fully qualified name for Collectors
	@Mapping(target = "subtaskIds", expression = "java(entity.getSubtasks() != null ? entity.getSubtasks().stream().map(t -> t.getId()).collect(java.util.stream.Collectors.toList()) : null)")
	@Mapping(target = "assignees", expression = "java(userMapper.entitiesToDto(entity.getAssignees()))")
	@Mapping(target = "comments", expression = "java(commentMapper.entitiesToDto(entity.getComments()))")
	@Mapping(target = "timeTrackings", expression = "java(timeTrackingMapper.entitiesToDto(entity.getTimeTrackings()))")
	@Mapping(target = "customFieldValues", expression = "java(customFieldValuesMapper.entitiesToDto(entity.getCustomFieldValues()))")
	@Mapping(target = "tags", expression = "java(tagMapper.entitiesToDto(entity.getTags()))")
	public abstract TaskResp entityToDto(Task entity);

	public abstract Task dtoToEntity(TaskReq savedTask);

	public abstract List<TaskResp> entitiesToDto(List<Task> entities);

	@BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
	public abstract void updateEntity(TaskReq req, @MappingTarget Task entity);
}
