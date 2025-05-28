package group.digitalspeak.taskly.mapper;

import java.util.List;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.springframework.beans.factory.annotation.Autowired;

import group.digitalspeak.taskly.dto.request.WorkspaceReq;
import group.digitalspeak.taskly.dto.response.WorkspaceResp;
import group.digitalspeak.taskly.model.entity.Workspace;

@Mapper(componentModel = "spring", uses = { SpaceMapper.class, WorkspaceMemberMapper.class })
public abstract class WorkspaceMapper { // Changed to abstract class

	@Autowired // Autowire the WorkspaceMemberMapper
	protected WorkspaceMemberMapper workspaceMemberMapper;

	@Mapping(target = "id", source = "entity.id")
	@Mapping(target = "createdAt", source = "entity.createdAt")
	@Mapping(target = "updatedAt", source = "entity.updatedAt")
	@Mapping(target = "spaces", source = "entity.spaces")
	// Explicitly call the WorkspaceMemberMapper to convert the list
	@Mapping(target = "members", expression = "java(workspaceMemberMapper.entitiesToDto(entity.getMembers()))")
	public abstract WorkspaceResp entityToDto(Workspace entity); // Changed to abstract method

	public abstract Workspace dtoToEntity(WorkspaceReq savedWorkspace); // Changed to abstract method

	@Mapping(target = "updatedAt", source = "entity.updatedAt")
	public abstract List<WorkspaceResp> entitiesToDto(List<Workspace> entities); // Changed to abstract method
}