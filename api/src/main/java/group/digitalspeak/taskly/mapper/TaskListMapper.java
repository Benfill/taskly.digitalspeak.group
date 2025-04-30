package group.digitalspeak.taskly.mapper;

import java.util.List;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import group.digitalspeak.taskly.dto.request.TaskListReq;
import group.digitalspeak.taskly.dto.response.TaskListResp;
import group.digitalspeak.taskly.model.entity.TaskList;

@Mapper(componentModel = "spring")
public interface TaskListMapper {

	@Mapping(target = "id", source = "entity.id")
	TaskListResp entityToDto(TaskList entity);

	TaskList dtoToEntity(TaskListReq savedTaskList);

	@Mapping(target = "updatedAt", source = "entity.updatedAt")
	List<TaskListResp> entitiesToDto(List<TaskList> entities);
}