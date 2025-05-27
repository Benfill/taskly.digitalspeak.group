package com.service.auth.mapper;

import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.Set;
import java.util.stream.Collectors;

import org.mapstruct.BeanMapping;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.NullValuePropertyMappingStrategy;

import com.service.auth.dto.ApplicationDTOs;
import com.service.auth.dto.RoleDTOs;
import com.service.auth.model.Application;
import com.service.auth.model.Role;

@Mapper(componentModel = "spring", config = CentralMapperConfig.class)
public interface ApplicationMapper {

	@Mapping(target = "id", ignore = true)
	@Mapping(target = "apiKey", ignore = true)
	@Mapping(target = "active", constant = "true")
	@Mapping(target = "createdAt", ignore = true)
	@Mapping(target = "updatedAt", ignore = true)
	@Mapping(target = "roles", ignore = true)
	Application toEntity(ApplicationDTOs.CreateRequest dto);

	@Mapping(target = "roles", expression = "java(mapRolesToSimpleResponses(entity.getRoles()))")
	ApplicationDTOs.Response toDto(Application entity);

	@BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
	void updateFromDto(ApplicationDTOs.UpdateRequest dto, @MappingTarget Application entity);

	default Set<RoleDTOs.SimpleResponse> mapRolesToSimpleResponses(Set<Role> roles) {
		if (roles == null) {
			return null;
		}
		return roles.stream().map(role -> RoleDTOs.SimpleResponse.builder().id(role.getId()).name(role.getName())
				.description(role.getDescription()).build()).collect(Collectors.toSet());
	}

	// Type conversion methods
	default Instant map(LocalDateTime localDateTime) {
		return localDateTime != null ? localDateTime.toInstant(ZoneOffset.UTC) : null;
	}

	default LocalDateTime map(Instant instant) {
		return instant != null ? LocalDateTime.ofInstant(instant, ZoneOffset.UTC) : null;
	}
}