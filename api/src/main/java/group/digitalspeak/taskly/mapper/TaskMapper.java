package group.digitalspeak.taskly.mapper;

import java.util.List;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import group.digitalspeak.taskly.dto.request.TaskReq;
import group.digitalspeak.taskly.dto.response.TaskResp;
import group.digitalspeak.taskly.model.entity.Task;

@Mapper(componentModel = "spring")
public interface TaskMapper {

	@Mapping(target = "id", source = "entity.id")
	TaskResp entityToDto(Task entity);

	Task dtoToEntity(TaskReq savedTask);

	@Mapping(target = "updatedAt", source = "entity.updatedAt")
	List<TaskResp> entitiesToDto(List<Task> entities);
}