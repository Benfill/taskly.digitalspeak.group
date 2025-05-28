package group.digitalspeak.taskly.repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import group.digitalspeak.taskly.model.entity.Folder;
import group.digitalspeak.taskly.model.entity.Space;
import group.digitalspeak.taskly.model.entity.TaskList;

@Repository
public interface TaskListRepository extends JpaRepository<TaskList, UUID> {
	List<TaskList> findBySpaceId(UUID spaceId);

	List<TaskList> findByFolderId(UUID folderId);

	List<TaskList> findBySpaceIdAndNameContainingIgnoreCase(UUID spaceId, String name);

	Optional<TaskList> findByNameAndSpaceAndFolder(String taskListName, Space space, Folder subFolder);
}