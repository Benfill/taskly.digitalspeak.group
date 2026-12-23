package group.digitalspeak.taskly.mapper;

import org.mapstruct.NullValuePropertyMappingStrategy;
import org.mapstruct.MappingTarget;
import org.mapstruct.BeanMapping;
import java.util.List;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import group.digitalspeak.taskly.dto.request.StatusReq;
import group.digitalspeak.taskly.dto.response.StatusResp;
import group.digitalspeak.taskly.model.entity.Status;

@Mapper(componentModel = "spring", uses = { TaskTypeMapper.class }) // Removed SpaceMapper from uses
public interface StatusMapper {
	@Mapping(target = "id", source = "entity.id")
	@Mapping(target = "createdAt", source = "entity.createdAt")
	@Mapping(target = "updatedAt", source = "entity.updatedAt")
	@Mapping(target = "type", source = "entity.type")
	@Mapping(target = "spaceId", source = "entity.space.id") // Map to ID
	StatusResp entityToDto(Status entity);

	Status dtoToEntity(StatusReq req);

	List<StatusResp> entitiesToDto(List<Status> entities);

	@BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
	void updateEntity(StatusReq req, @MappingTarget Status entity);
}
