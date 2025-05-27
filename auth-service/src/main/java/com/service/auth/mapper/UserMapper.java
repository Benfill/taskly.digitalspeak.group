package com.service.auth.mapper;

import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneOffset;

import org.mapstruct.BeanMapping;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.NullValuePropertyMappingStrategy;

import com.service.auth.dto.AuthDTOs;
import com.service.auth.dto.UserDTOs;
import com.service.auth.model.User;

@Mapper(componentModel = "spring", config = CentralMapperConfig.class)
public interface UserMapper {

	@Mapping(target = "id", ignore = true)
	@Mapping(target = "enabled", constant = "true")
	@Mapping(target = "using2FA", constant = "false")
	@Mapping(target = "secret2FA", ignore = true)
	@Mapping(target = "createdAt", ignore = true)
	@Mapping(target = "updatedAt", ignore = true)
	@Mapping(target = "userRoles", ignore = true)
	@Mapping(target = "username", ignore = true)
	@Mapping(target = "profilePictureUrl", ignore = true)
	@Mapping(target = "isVerified", ignore = true)
	User toEntity(AuthDTOs.RegisterRequest dto);

	@Mapping(target = "id", ignore = true)
	@Mapping(target = "enabled", constant = "true")
	@Mapping(target = "using2FA", constant = "false")
	@Mapping(target = "secret2FA", ignore = true)
	@Mapping(target = "createdAt", ignore = true)
	@Mapping(target = "updatedAt", ignore = true)
	@Mapping(target = "userRoles", ignore = true)
	@Mapping(target = "username", ignore = true)
	@Mapping(target = "isVerified", ignore = true)
	User toEntity(UserDTOs.RegisterRequest dto);

	@Mapping(target = "userRoles", ignore = true)
	UserDTOs.Response toDto(User entity);

	AuthDTOs.UserResponse toAuthResponseDto(User entity);

	@BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
	void updateFromDto(UserDTOs.UpdateRequest dto, @MappingTarget User entity);

	// Type conversion methods
	default Instant map(LocalDateTime localDateTime) {
		return localDateTime != null ? localDateTime.toInstant(ZoneOffset.UTC) : null;
	}

	default LocalDateTime map(Instant instant) {
		return instant != null ? LocalDateTime.ofInstant(instant, ZoneOffset.UTC) : null;
	}
}