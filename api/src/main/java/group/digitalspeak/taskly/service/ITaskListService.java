package group.digitalspeak.taskly.service;

import java.util.List;
import java.util.UUID;

import group.digitalspeak.taskly.dto.request.TaskListReq;
import group.digitalspeak.taskly.dto.response.TaskListResp;
import group.digitalspeak.taskly.model.entity.TaskList;

public interface ITaskListService {
	TaskListResp createList(TaskListReq list);

	TaskListResp updateList(UUID id, TaskListReq list);

	void deleteList(UUID id);

	TaskList getById(UUID id);

	TaskListResp getListById(UUID id);

	List<TaskListResp> getAllListsBySpace(UUID spaceId);

	List<TaskListResp> getAllListsByFolder(UUID folderId);

	List<TaskListResp> searchLists(UUID spaceId, String name);
}