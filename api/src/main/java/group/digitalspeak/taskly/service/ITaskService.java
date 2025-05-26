package group.digitalspeak.taskly.service;

import java.util.List;
import java.util.UUID;

import group.digitalspeak.taskly.dto.request.TaskDateDto;
import group.digitalspeak.taskly.dto.request.TaskReq;
import group.digitalspeak.taskly.dto.request.TypeAssignmentReq;
import group.digitalspeak.taskly.dto.response.GlobalResp;
import group.digitalspeak.taskly.dto.response.TaskResp;
import group.digitalspeak.taskly.model.entity.Status;

public interface ITaskService {
	TaskResp createTask(TaskReq task);

	TaskResp updateTask(UUID id, TaskReq task);

	void deleteTask(UUID id);

	TaskResp getTaskById(UUID id);

	List<TaskResp> getAllTasksByList(UUID listId);

	TaskResp changeTaskStatus(UUID taskId, Status status);

	TaskResp assignTaskToUser(UUID taskId, UUID userId);

	TaskResp addTagToTask(UUID taskId, UUID tagId);

	List<TaskResp> searchTasks(String query);

	List<TaskResp> getTasksWithDueDateBetween(TaskDateDto dto);

	TaskResp unassignTaskFromUser(UUID taskId, UUID userId);

	TaskResp getSubtask(UUID parentTaskId);

	GlobalResp assignTypeToTask(TypeAssignmentReq req);
}