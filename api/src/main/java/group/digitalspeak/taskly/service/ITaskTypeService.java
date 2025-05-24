package group.digitalspeak.taskly.service;

import java.util.UUID;

import group.digitalspeak.taskly.dto.request.TaskTypeReq;
import group.digitalspeak.taskly.dto.response.TaskTypeResp;
import group.digitalspeak.taskly.model.entity.TaskType;

public interface ITaskTypeService {
	TaskTypeResp createTaskType(TaskTypeReq req);

	TaskTypeResp updateTaskType(UUID id, TaskTypeReq req);

	void deleteTaskType(UUID id);

	TaskTypeResp getTaskTypeById(UUID id);

	TaskType getById(UUID id);
}
