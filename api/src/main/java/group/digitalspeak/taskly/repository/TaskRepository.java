package group.digitalspeak.taskly.repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import group.digitalspeak.taskly.model.entity.Task;

@Repository
public interface TaskRepository extends JpaRepository<Task, UUID> {
	List<Task> findByListId(UUID listId);

	List<Task> findByParentId(UUID parentId);

	List<Task> findByNameContainingIgnoreCase(String name);

	List<Task> findByStatusId(UUID statusId);

	List<Task> findByDueDateBetween(LocalDateTime start, LocalDateTime end);
}
