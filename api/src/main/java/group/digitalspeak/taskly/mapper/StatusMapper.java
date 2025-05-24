package group.digitalspeak.taskly.mapper;

import java.util.List;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import group.digitalspeak.taskly.dto.request.StatusReq;
import group.digitalspeak.taskly.dto.response.StatusResp;
import group.digitalspeak.taskly.model.entity.Status;

@Mapper(componentModel = "spring")
public interface StatusMapper {

	@Mapping(target = "id", source = "entity.id")
	StatusResp entityToDto(Status entity);

	Status dtoToEntity(StatusReq savedStatus);

	@Mapping(target = "updatedAt", source = "entity.updatedAt")
	List<StatusResp> entitiesToDto(List<Status> entities);
}
