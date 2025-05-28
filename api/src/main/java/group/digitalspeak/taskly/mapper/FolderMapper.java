package group.digitalspeak.taskly.mapper;

import java.util.List;
// Removed: import java.util.stream.Collectors; // No longer needed directly in interface

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.springframework.beans.factory.annotation.Autowired; // Added Autowired

import group.digitalspeak.taskly.dto.request.FolderReq;
import group.digitalspeak.taskly.dto.response.FolderResp;
import group.digitalspeak.taskly.model.entity.Folder;

@Mapper(componentModel = "spring", uses = { TaskListMapper.class }) // Removed SpaceMapper from uses
public abstract class FolderMapper { // Changed to abstract class

	@Autowired // Autowire TaskListMapper
	protected TaskListMapper taskListMapper;

	@Mapping(target = "id", source = "entity.id")
	@Mapping(target = "createdAt", source = "entity.createdAt")
	@Mapping(target = "updatedAt", source = "entity.updatedAt")
	@Mapping(target = "spaceId", source = "entity.space.id") // Map to ID
	@Mapping(target = "lists", expression = "java(taskListMapper.entitiesToDto(entity.getLists()))")
	@Mapping(target = "parentId", source = "entity.parent.id") // Map to ID
	// Use fully qualified name for Collectors
	@Mapping(target = "subfolderIds", expression = "java(entity.getSubfolders() != null ? entity.getSubfolders().stream().map(f -> f.getId()).collect(java.util.stream.Collectors.toList()) : null)")
	public abstract FolderResp entityToDto(Folder entity);

	public abstract Folder dtoToEntity(FolderReq savedFolder); // Keep this if you have FolderReq

	public abstract List<FolderResp> entitiesToDto(List<Folder> entities);
}