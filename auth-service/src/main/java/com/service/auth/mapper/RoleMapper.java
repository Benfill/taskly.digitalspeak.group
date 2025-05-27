package com.service.auth.mapper;

import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneOffset;

import org.mapstruct.BeanMapping;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.NullValuePropertyMappingStrategy;

import com.service.auth.dto.RoleDTOs;
import com.service.auth.model.Role;

@Mapper(componentModel = "spring", config = CentralMapperConfig.class)
public interface RoleMapper {

	@Mapping(target = "id", ignore = true)
	@Mapping(target = "createdAt", ignore = true)
	@Mapping(target = "updatedAt", ignore = true)
	@Mapping(target = "application", ignore = true)
	Role toEntity(RoleDTOs.CreateRequest dto);

	@Mapping(target = "applicationId", source = "application.id")
	@Mapping(target = "applicationName", source = "application.name")
	RoleDTOs.Response toDto(Role entity);

	RoleDTOs.SimpleResponse toSimpleDto(Role entity);

	@BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
	void updateFromDto(RoleDTOs.UpdateRequest dto, @MappingTarget Role entity);

	// Type conversion methods
	default Instant map(LocalDateTime localDateTime) {
		return localDateTime != null ? localDateTime.toInstant(ZoneOffset.UTC) : null;
	}

	default LocalDateTime map(Instant instant) {
		return instant != null ? LocalDateTime.ofInstant(instant, ZoneOffset.UTC) : null;
	}
}