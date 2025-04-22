package com.service.auth.mapper;

import java.util.Set;
import java.util.stream.Collectors;

import org.mapstruct.BeanMapping;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.Named;
import org.mapstruct.NullValuePropertyMappingStrategy;

import com.service.auth.dto.ApplicationDTOs;
import com.service.auth.dto.RoleDTOs;
import com.service.auth.model.Application;
import com.service.auth.model.Role;

@Mapper(componentModel = "spring")
public interface ApplicationMapper {

	@Mapping(target = "id", ignore = true)
	@Mapping(target = "apiKey", ignore = true)
	@Mapping(target = "active", constant = "true")
	@Mapping(target = "createdAt", ignore = true)
	@Mapping(target = "updatedAt", ignore = true)
	@Mapping(target = "roles", ignore = true)
	Application toEntity(ApplicationDTOs.CreateRequest dto);

	@Mapping(target = "roles", source = "roles", qualifiedByName = "mapRoles")
	ApplicationDTOs.Response toDto(Application entity);

	@Named("mapRoles")
	default Set<RoleDTOs.SimpleResponse> mapRoles(Set<Role> roles) {
		if (roles == null) {
			return Set.of();
		}
		return roles.stream()
				.map(role -> new RoleDTOs.SimpleResponse(role.getId(), role.getName(), role.getDescription()))
				.collect(Collectors.toSet());
	}

	@BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
	void updateFromDto(ApplicationDTOs.UpdateRequest dto, @MappingTarget Application entity);
}