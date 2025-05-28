package group.digitalspeak.taskly.mapper;

import java.util.List;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.springframework.beans.factory.annotation.Autowired; // Added Autowired

import group.digitalspeak.taskly.dto.request.TaskListReq;
import group.digitalspeak.taskly.dto.response.TaskListResp;
import group.digitalspeak.taskly.model.entity.TaskList;

@Mapper(componentModel = "spring", uses = { TaskMapper.class }) // Removed SpaceMapper and FolderMapper
public abstract class TaskListMapper { // Changed to abstract class

	@Autowired // Autowire TaskMapper
	protected TaskMapper taskMapper;

	@Mapping(target = "id", source = "entity.id")
	@Mapping(target = "createdAt", source = "entity.createdAt")
	@Mapping(target = "updatedAt", source = "entity.updatedAt")
	@Mapping(target = "spaceId", source = "entity.space.id") // Map to ID
	@Mapping(target = "folderId", source = "entity.folder.id") // Map to ID
	@Mapping(target = "tasks", expression = "java(taskMapper.entitiesToDto(entity.getTasks()))")
	public abstract TaskListResp entityToDto(TaskList entity);

	public abstract TaskList dtoToEntity(TaskListReq savedTaskList); // Keep this if you have
	// TaskListReq

	public abstract List<TaskListResp> entitiesToDto(List<TaskList> entities);
}