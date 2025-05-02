package group.digitalspeak.taskly.mapper;

import java.util.List;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import group.digitalspeak.taskly.dto.request.TagReq;
import group.digitalspeak.taskly.dto.response.TagResp;
import group.digitalspeak.taskly.model.entity.Tag;

@Mapper(componentModel = "spring")
public interface TagMapper {

	@Mapping(target = "id", source = "entity.id")
	TagResp entityToDto(Tag entity);

	Tag dtoToEntity(TagReq savedTag);

	@Mapping(target = "updatedAt", source = "entity.updatedAt")
	List<TagResp> entitiesToDto(List<Tag> entities);
}
