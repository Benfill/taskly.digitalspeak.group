package group.digitalspeak.taskly.service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

import group.digitalspeak.taskly.model.entity.Task;

public interface ITaskService {
	Task createTask(UUID listId, Task task);

	Task updateTask(UUID id, Task task);

	void deleteTask(UUID id);

	Task getTaskById(UUID id);

	List<Task> getAllTasksByList(UUID listId);

	List<Task> getSubtasks(UUID parentTaskId);

	Task changeTaskStatus(UUID taskId, UUID statusId);

	Task assignTaskToUser(UUID taskId, UUID userId);

	Task addTagToTask(UUID taskId, UUID tagId);

	List<Task> searchTasks(String query);

	List<Task> getTasksWithDueDateBetween(LocalDateTime start, LocalDateTime end);
}