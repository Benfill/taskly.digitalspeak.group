package group.digitalspeak.taskly.mapper;

import java.util.List;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import group.digitalspeak.taskly.dto.request.WorkspaceMemberReq;
import group.digitalspeak.taskly.dto.response.WorkspaceMemberResp;
import group.digitalspeak.taskly.model.entity.WorkspaceMember;

@Mapper(componentModel = "spring", uses = { UserMapper.class }) // Added uses
public interface WorkspaceMemberMapper {

	@Mapping(target = "id", source = "entity.id")
	@Mapping(target = "createdAt", source = "entity.createdAt")
	@Mapping(target = "updatedAt", source = "entity.updatedAt")
	@Mapping(target = "user", source = "entity.user")
	WorkspaceMemberResp entityToDto(WorkspaceMember entity);

	WorkspaceMember dtoToEntity(WorkspaceMemberReq savedWorkspace);

	@Mapping(target = "updatedAt", source = "entity.updatedAt")
	List<WorkspaceMemberResp> entitiesToDto(List<WorkspaceMember> entities);
}