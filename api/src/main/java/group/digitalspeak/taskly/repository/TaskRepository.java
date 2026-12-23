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

	Task findBySubtasksId(UUID subtaskId);

	@Query("SELECT t FROM Task t WHERE LOWER(t.name) LIKE LOWER(CONCAT('%', :name, '%')) AND EXISTS (SELECT 1 FROM WorkspaceMember m "
			+ "WHERE m.workspace = t.taskList.space.workspace AND m.user.id = :userId)")
	List<Task> searchByNameForMember(@Param("name") String name, @Param("userId") UUID userId);

	@Query("SELECT t FROM Task t WHERE t.status.id = :statusId")
	List<Task> findByStatusId(@Param("statusId") UUID statusId);

	@Query("SELECT t FROM Task t WHERE t.dueDate BETWEEN :start AND :end AND EXISTS (SELECT 1 FROM WorkspaceMember m "
			+ "WHERE m.workspace = t.taskList.space.workspace AND m.user.id = :userId)")
	List<Task> findByDueDateBetweenForMember(@Param("start") LocalDateTime start, @Param("end") LocalDateTime end,
			@Param("userId") UUID userId);
}
