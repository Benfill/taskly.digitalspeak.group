package group.digitalspeak.taskly.service;

import java.util.List;
import java.util.UUID;

import group.digitalspeak.taskly.model.entity.TaskList;

public interface IListService {
	TaskList createList(UUID spaceId, UUID folderId, TaskList list);

	TaskList updateList(UUID id, TaskList list);

	void deleteList(UUID id);

	TaskList getListById(UUID id);

	List<TaskList> getAllListsBySpace(UUID spaceId);

	List<TaskList> getAllListsByFolder(UUID folderId);

	List<TaskList> searchLists(UUID spaceId, String name);
}