package group.digitalspeak.taskly.repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import group.digitalspeak.taskly.model.entity.CustomField;
import group.digitalspeak.taskly.model.entity.Space;
import group.digitalspeak.taskly.model.entity.enums.FieldTypeEnum;

@Repository
public interface CustomFieldRepository extends JpaRepository<CustomField, UUID> {
	List<CustomField> findBySpaceId(UUID spaceId);

	List<CustomField> findBySpaceIdAndType(UUID spaceId, FieldTypeEnum type);

	List<CustomField> findByNameContainingIgnoreCase(String name);

	Optional<CustomField> findByNameAndSpace(String priorityFieldName, Space space);
}