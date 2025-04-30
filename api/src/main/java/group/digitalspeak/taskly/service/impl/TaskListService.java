package group.digitalspeak.taskly.service.impl;

import java.util.List;
import java.util.UUID;

import org.springframework.data.rest.webmvc.ResourceNotFoundException;
import org.springframework.stereotype.Service;

import group.digitalspeak.taskly.dto.request.TaskListReq;
import group.digitalspeak.taskly.dto.response.TaskListResp;
import group.digitalspeak.taskly.mapper.TaskListMapper;
import group.digitalspeak.taskly.model.entity.TaskList;
import group.digitalspeak.taskly.repository.TaskListRepository;
import group.digitalspeak.taskly.service.ITaskListService;

@Service
public class TaskListService implements ITaskListService {
	private TaskListRepository repository;
	private TaskListMapper mapper;

	private TaskList getById(UUID id) {
		return repository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Task List not found"));
	}

	@Override
	public TaskListResp createList(TaskListReq TaskList) {
		TaskList newTaskList = mapper.dtoToEntity(TaskList);
		return mapper.entityToDto(repository.save(newTaskList));
	}

	@Override
	public TaskListResp updateList(UUID id, TaskListReq dto) {
		TaskList exisitentTaskList = getById(id);
		return null;
	}

	@Override
	public void deleteList(UUID id) {
		TaskList exisitentTaskList = getById(id);
		repository.delete(exisitentTaskList);
	}

	@Override
	public List<TaskListResp> getAllListsBySpace(UUID spaceId) {
		return mapper.entitiesToDto(repository.findBySpaceId(spaceId));
	}

	@Override
	public List<TaskListResp> getAllListsByFolder(UUID folderId) {
		return mapper.entitiesToDto(repository.findByFolderId(folderId));
	}

	@Override
	public List<TaskListResp> searchLists(UUID spaceId, String name) {
		return mapper.entitiesToDto(repository.findBySpaceIdAndNameContainingIgnoreCase(spaceId, name));
	}

	@Override
	public TaskListResp getListById(UUID id) {
		return mapper.entityToDto(getById(id));
	}
}
