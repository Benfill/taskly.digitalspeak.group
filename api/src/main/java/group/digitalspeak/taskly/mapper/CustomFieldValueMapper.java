package group.digitalspeak.taskly.mapper;

import java.util.List;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import group.digitalspeak.taskly.dto.response.CustomFieldValueResp;
import group.digitalspeak.taskly.model.entity.CustomFieldValue;

@Mapper(componentModel = "spring", uses = { CustomFieldMapper.class })
public interface CustomFieldValueMapper {
	@Mapping(target = "id", source = "entity.id")
	@Mapping(target = "createdAt", source = "entity.createdAt")
	@Mapping(target = "updatedAt", source = "entity.updatedAt")
	@Mapping(target = "customField", source = "entity.field")
	@Mapping(target = "value", source = "entity.value") // This mapping now uses the default method below
	CustomFieldValueResp entityToDto(CustomFieldValue entity);

	List<CustomFieldValueResp> entitiesToDto(List<CustomFieldValue> entities);

	/**
	 * Custom mapping method to convert an Object to a String. This is used by
	 * MapStruct when a source property is Object and the target is String.
	 * 
	 * @param value The object to convert.
	 * @return The String representation of the object, or null if the object is
	 *         null.
	 */
	default String map(Object value) {
		return value != null ? value.toString() : null;
	}
}