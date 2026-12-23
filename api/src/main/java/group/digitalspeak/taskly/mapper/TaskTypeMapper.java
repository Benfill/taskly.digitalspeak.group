package group.digitalspeak.taskly.mapper;

import org.mapstruct.NullValuePropertyMappingStrategy;
import org.mapstruct.MappingTarget;
import org.mapstruct.BeanMapping;
import java.util.List;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import group.digitalspeak.taskly.dto.request.TaskTypeReq;
import group.digitalspeak.taskly.dto.response.TaskTypeResp;
import group.digitalspeak.taskly.model.entity.TaskType;

@Mapper(componentModel = "spring")
public interface TaskTypeMapper {

	@Mapping(target = "id", source = "entity.id")
	@Mapping(target = "createdAt", source = "entity.createdAt")
	@Mapping(target = "updatedAt", source = "entity.updatedAt")
	TaskTypeResp entityToDto(TaskType entity);

	TaskType dtoToEntity(TaskTypeReq savedTaskType);

	@Mapping(target = "updatedAt", source = "entity.updatedAt")
	List<TaskTypeResp> entitiesToDto(List<TaskType> entities);

	@BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
	void updateEntity(TaskTypeReq req, @MappingTarget TaskType entity);
}
