package group.digitalspeak.taskly.mapper;

import java.util.List;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import group.digitalspeak.taskly.dto.response.CommentResp;
import group.digitalspeak.taskly.model.entity.Comment;

@Mapper(componentModel = "spring", uses = { UserMapper.class })
public interface CommentMapper {
	@Mapping(target = "id", source = "entity.id")
	@Mapping(target = "createdAt", source = "entity.createdAt")
	@Mapping(target = "updatedAt", source = "entity.updatedAt")
	@Mapping(target = "author", source = "entity.creator")
	CommentResp entityToDto(Comment entity);

	List<CommentResp> entitiesToDto(List<Comment> entities);
}