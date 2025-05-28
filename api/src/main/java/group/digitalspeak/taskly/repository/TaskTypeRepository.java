package group.digitalspeak.taskly.repository;

import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import group.digitalspeak.taskly.model.entity.TaskType;

@Repository
public interface TaskTypeRepository extends JpaRepository<TaskType, UUID> {

	Optional<TaskType> findByName(String bugTypeName);

}
