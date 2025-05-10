package com.service.auth.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import com.service.auth.dto.UserRoleDTOs;
import com.service.auth.model.UserRole;

@Mapper(componentModel = "spring")
public interface UserRoleMapper {

	@Mapping(target = "id", ignore = true)
	@Mapping(target = "createdAt", ignore = true)
	@Mapping(target = "updatedAt", ignore = true)
	@Mapping(target = "user", ignore = true)
	@Mapping(target = "role", ignore = true)
	@Mapping(target = "application", ignore = true)
	UserRole toEntity(UserRoleDTOs.AssignRequest dto);

	@Mapping(target = "userId", source = "user.id")
	@Mapping(target = "roleId", source = "role.id")
	@Mapping(target = "roleName", source = "role.name")
	@Mapping(target = "applicationId", source = "application.id")
	@Mapping(target = "applicationName", source = "application.name")
	UserRoleDTOs.Response toDto(UserRole entity);
}