package group.digitalspeak.taskly.mapper;

import java.util.List;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import group.digitalspeak.taskly.dto.request.SpaceReq;
import group.digitalspeak.taskly.dto.response.SpaceResp;
import group.digitalspeak.taskly.model.entity.Space;

@Mapper(componentModel = "spring")
public interface SpaceMapper {

	@Mapping(target = "id", source = "entity.id")
	SpaceResp entityToDto(Space entity);

	Space dtoToEntity(SpaceReq savedSpace);

	@Mapping(target = "updatedAt", source = "entity.updatedAt")
	List<SpaceResp> entitiesToDto(List<Space> entities);
}
