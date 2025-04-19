package group.digitalspeak.taskly.service;

import java.util.List;
import java.util.UUID;

import group.digitalspeak.taskly.model.entity.CustomFieldValue;

public interface ICustomFieldValueService {
	CustomFieldValue setCustomFieldValue(UUID taskId, UUID fieldId, Object value);

	CustomFieldValue updateCustomFieldValue(UUID id, Object value);

	void deleteCustomFieldValue(UUID id);

	CustomFieldValue getCustomFieldValueById(UUID id);

	List<CustomFieldValue> getAllValuesForTask(UUID taskId);

	List<CustomFieldValue> getAllValuesForField(UUID fieldId);
}