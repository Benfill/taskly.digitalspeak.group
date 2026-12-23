package group.digitalspeak.taskly.mapper;

import org.mapstruct.NullValuePropertyMappingStrategy;
import org.mapstruct.MappingTarget;
import org.mapstruct.BeanMapping;
import java.util.List;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import group.digitalspeak.taskly.dto.request.TagReq;
import group.digitalspeak.taskly.dto.response.TagResp;
import group.digitalspeak.taskly.model.entity.Tag;

@Mapper(componentModel = "spring") // Removed uses = {SpaceMapper.class}
public interface TagMapper {
	@Mapping(target = "id", source = "entity.id")
	@Mapping(target = "createdAt", source = "entity.createdAt")
	@Mapping(target = "updatedAt", source = "entity.updatedAt")
	@Mapping(target = "spaceId", source = "entity.space.id") // Map to ID
	TagResp entityToDto(Tag entity);

	Tag dtoToEntity(TagReq req);

	List<TagResp> entitiesToDto(List<Tag> entities);

	@BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
	void updateEntity(TagReq req, @MappingTarget Tag entity);
}
