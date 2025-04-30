package group.digitalspeak.taskly.service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

import group.digitalspeak.taskly.dto.request.TaskReq;
import group.digitalspeak.taskly.dto.response.TaskResp;

public interface ITaskService {
	TaskResp createTask(TaskReq task);

	TaskResp updateTask(UUID id, TaskReq task);

	void deleteTask(UUID id);

	TaskResp getTaskById(UUID id);

	List<TaskResp> getAllTasksByList(UUID listId);

	List<TaskResp> getSubtasks(UUID parentTaskId);

	TaskResp changeTaskStatus(UUID taskId, UUID statusId);

	TaskResp assignTaskToUser(UUID taskId, UUID userId);

	TaskResp addTagToTask(UUID taskId, UUID tagId);

	List<TaskResp> searchTasks(String query);

	List<TaskResp> getTasksWithDueDateBetween(LocalDateTime start, LocalDateTime end);
}