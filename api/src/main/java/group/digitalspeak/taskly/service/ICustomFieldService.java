package group.digitalspeak.taskly.service;

import java.util.List;
import java.util.UUID;

import group.digitalspeak.taskly.model.entity.CustomField;
import group.digitalspeak.taskly.model.entity.enums.FieldTypeEnum;

public interface ICustomFieldService {
	CustomField createCustomField(UUID spaceId, CustomField field);

	CustomField updateCustomField(UUID id, CustomField field);

	void deleteCustomField(UUID id);

	CustomField getCustomFieldById(UUID id);

	List<CustomField> getAllCustomFieldsBySpace(UUID spaceId);

	List<CustomField> getCustomFieldsByType(UUID spaceId, FieldTypeEnum type);
}
