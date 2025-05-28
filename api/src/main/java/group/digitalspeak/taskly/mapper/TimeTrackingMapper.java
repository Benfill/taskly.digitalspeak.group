package group.digitalspeak.taskly.mapper;

import java.util.List;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import group.digitalspeak.taskly.dto.response.TimeTrackingResp;
import group.digitalspeak.taskly.model.entity.TimeTracking;

@Mapper(componentModel = "spring", uses = { UserMapper.class })
public interface TimeTrackingMapper {
	@Mapping(target = "id", source = "entity.id")
	@Mapping(target = "createdAt", source = "entity.createdAt")
	@Mapping(target = "updatedAt", source = "entity.updatedAt")
	@Mapping(target = "user", source = "entity.user")
	TimeTrackingResp entityToDto(TimeTracking entity);

	List<TimeTrackingResp> entitiesToDto(List<TimeTracking> entities);
}