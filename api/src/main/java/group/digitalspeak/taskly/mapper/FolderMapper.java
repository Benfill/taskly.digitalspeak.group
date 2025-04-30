package group.digitalspeak.taskly.mapper;

import java.util.List;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import group.digitalspeak.taskly.dto.request.FolderReq;
import group.digitalspeak.taskly.dto.response.FolderResp;
import group.digitalspeak.taskly.model.entity.Folder;

@Mapper(componentModel = "spring")
public interface FolderMapper {

	@Mapping(target = "id", source = "entity.id")
	FolderResp entityToDto(Folder entity);

	Folder dtoToEntity(FolderReq savedFolder);

	@Mapping(target = "updatedAt", source = "entity.updatedAt")
	List<FolderResp> entitiesToDto(List<Folder> entities);
}
