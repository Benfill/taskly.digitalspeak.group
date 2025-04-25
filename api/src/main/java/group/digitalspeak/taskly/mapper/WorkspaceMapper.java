
package group.digitalspeak.taskly.mapper;

import java.util.List;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import group.digitalspeak.taskly.dto.request.WorkspaceReq;
import group.digitalspeak.taskly.dto.response.WorkspaceResp;
import group.digitalspeak.taskly.model.entity.Workspace;

@Mapper(componentModel = "spring")
public interface WorkspaceMapper {

	@Mapping(target = "id", source = "entity.id")
	WorkspaceResp entityToDto(Workspace entity);

	Workspace dtoToEntity(WorkspaceReq savedWorkspace);

	@Mapping(target = "updatedAt", source = "entity.updatedAt")
	List<WorkspaceResp> entitiesToDto(List<Workspace> entities);
}
