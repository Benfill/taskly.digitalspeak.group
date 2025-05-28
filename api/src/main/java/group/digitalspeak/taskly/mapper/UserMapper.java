package group.digitalspeak.taskly.mapper;

import java.util.List;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import group.digitalspeak.taskly.dto.auth.UserResponseDTO;
import group.digitalspeak.taskly.model.entity.User;

@Mapper(componentModel = "spring")
public interface UserMapper {

	@Mapping(target = "id", source = "entity.id")
	UserResponseDTO entityToDto(User entity);

	@Mapping(target = "updatedAt", source = "entity.updatedAt")
	List<UserResponseDTO> entitiesToDto(List<User> entities);
}
