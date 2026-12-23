package group.digitalspeak.taskly.mapper;

import org.mapstruct.NullValuePropertyMappingStrategy;
import org.mapstruct.MappingTarget;
import org.mapstruct.BeanMapping;
import java.util.List;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.springframework.beans.factory.annotation.Autowired; // Added Autowired

import group.digitalspeak.taskly.dto.request.SpaceReq;
import group.digitalspeak.taskly.dto.response.SpaceResp;
import group.digitalspeak.taskly.model.entity.Space;

@Mapper(componentModel = "spring", uses = { TaskListMapper.class, FolderMapper.class, StatusMapper.class,
		CustomFieldMapper.class }) // Removed WorkspaceMapper from uses
public abstract class SpaceMapper { // Changed to abstract class

	@Autowired // Autowire FolderMapper
	protected FolderMapper folderMapper;
	@Autowired // Autowire TaskListMapper
	protected TaskListMapper taskListMapper;
	@Autowired // Autowire StatusMapper
	protected StatusMapper statusMapper;
	@Autowired // Autowire CustomFieldMapper
	protected CustomFieldMapper customFieldMapper;

	@Mapping(target = "id", source = "entity.id")
	@Mapping(target = "createdAt", source = "entity.createdAt")
	@Mapping(target = "updatedAt", source = "entity.updatedAt")
	@Mapping(target = "workspaceId", source = "entity.workspace.id") // Map to ID
	@Mapping(target = "lists", expression = "java(taskListMapper.entitiesToDto(entity.getLists()))")
	@Mapping(target = "folders", expression = "java(folderMapper.entitiesToDto(entity.getFolders()))")
	@Mapping(target = "statuses", expression = "java(statusMapper.entitiesToDto(entity.getStatuses()))")
	@Mapping(target = "customFields", expression = "java(customFieldMapper.entitiesToDto(entity.getCustomFields()))")
	public abstract SpaceResp entityToDto(Space entity);

	public abstract Space dtoToEntity(SpaceReq savedSpace);

	public abstract List<SpaceResp> entitiesToDto(List<Space> entities);

	@BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
	public abstract void updateEntity(SpaceReq req, @MappingTarget Space entity);
}
