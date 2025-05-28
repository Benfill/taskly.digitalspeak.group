package group.digitalspeak.taskly.mapper;

import java.util.List;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import group.digitalspeak.taskly.dto.response.CustomFieldResp;
import group.digitalspeak.taskly.model.entity.CustomField;

@Mapper(componentModel = "spring") // Removed uses = {SpaceMapper.class} as we use ID
public interface CustomFieldMapper {
	@Mapping(target = "id", source = "entity.id")
	@Mapping(target = "createdAt", source = "entity.createdAt")
	@Mapping(target = "updatedAt", source = "entity.updatedAt")
	@Mapping(target = "spaceId", source = "entity.space.id") // Map to ID
	CustomFieldResp entityToDto(CustomField entity);

	List<CustomFieldResp> entitiesToDto(List<CustomField> entities);
}