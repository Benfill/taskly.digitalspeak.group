package com.service.auth.mapper;

import java.util.UUID;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Named;

import com.service.auth.dto.AuthDTOs;
import com.service.auth.model.User;

@Mapper(componentModel = "spring")
public interface UserMapper {
	@Mapping(target = "id", ignore = true)
	@Mapping(target = "enabled", constant = "true")
	@Mapping(target = "using2FA", constant = "false")
	@Mapping(target = "secret2FA", ignore = true)
	@Mapping(target = "createdAt", ignore = true)
	@Mapping(target = "updatedAt", ignore = true)
	@Mapping(target = "userRoles", ignore = true)
	User toEntity(AuthDTOs.RegisterRequest dto);

	@Mapping(target = "id", source = "id", qualifiedByName = "uuidToString")
	AuthDTOs.UserResponse toDto(User user);

	@Named("uuidToString")
	default String uuidToString(UUID uuid) {
		return uuid != null ? uuid.toString() : null;
	}
}