/*
 * package group.digitalspeak.taskly.mapper;
 * 
 * import org.mapstruct.Mapper; import
 * org.springframework.web.bind.annotation.Mapping;
 * 
 * import group.digitalspeak.taskly.dto.response.WorkspaceResp; import
 * group.digitalspeak.taskly.model.entity.Workspace;
 * 
 * @Mapper(componentModel = "spring") public interface WorkspaceMapper {
 * 
 * @Mapping(target = "id", source = "entity.id")
 * 
 * @Mapping(target = "createdAt", source = "entity.createdAt")
 * 
 * @Mapping(target = "updatedAt", source = "entity.updatedAt")
 * List<WorkspaceResp> entitiesToDto(List<Workspace> entities); }
 */