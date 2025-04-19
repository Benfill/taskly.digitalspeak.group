package group.digitalspeak.taskly.repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import group.digitalspeak.taskly.model.entity.CustomFieldValue;

@Repository
public interface CustomFieldValueRepository extends JpaRepository<CustomFieldValue, UUID> {
	List<CustomFieldValue> findByTaskId(UUID taskId);

	List<CustomFieldValue> findByFieldId(UUID fieldId);

	Optional<CustomFieldValue> findByTaskIdAndFieldId(UUID taskId, UUID fieldId);
}