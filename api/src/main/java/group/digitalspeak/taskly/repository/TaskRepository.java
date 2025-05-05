package group.digitalspeak.taskly.repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import group.digitalspeak.taskly.model.entity.Task;

@Repository
public interface TaskRepository extends JpaRepository<Task, UUID> {
	@Query("SELECT t FROM Task t WHERE t.taskList.id = :listId")
	List<Task> findByListId(@Param("listId") UUID listId);

	@Query("SELECT t FROM Task t WHERE t.parent.id = :parentId")
	List<Task> findByParentId(@Param("parentId") UUID parentId);

//	List<Task> findBySubTask(UUID subId);

	List<Task> findByNameContainingIgnoreCase(String name);

	@Query("SELECT t FROM Task t WHERE t.status.id = :statusId")
	List<Task> findByStatusId(@Param("statusId") UUID statusId);

	List<Task> findByDueDateBetween(LocalDateTime start, LocalDateTime end);
}
