package group.digitalspeak.taskly.service.impl;

import jakarta.validation.ValidationException;
import group.digitalspeak.taskly.vallidation.WorkspaceValidation;
import java.util.List;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import group.digitalspeak.taskly.exception.ResourceNotFoundException;
import org.springframework.stereotype.Service;

import group.digitalspeak.taskly.dto.request.TaskListReq;
import group.digitalspeak.taskly.dto.response.TaskListResp;
import group.digitalspeak.taskly.mapper.TaskListMapper;
import group.digitalspeak.taskly.model.entity.Folder;
import group.digitalspeak.taskly.model.entity.Space;
import group.digitalspeak.taskly.model.entity.TaskList;
import group.digitalspeak.taskly.repository.TaskListRepository;
import group.digitalspeak.taskly.service.IFolderService;
import group.digitalspeak.taskly.service.ISpaceService;
import group.digitalspeak.taskly.service.ITaskListService;

@Service
public class TaskListService implements ITaskListService {
	@Autowired
	private TaskListRepository repository;
	@Autowired
	private TaskListMapper mapper;
	@Autowired
	private ISpaceService spaceService;
	@Autowired
	private IFolderService folderService;

	@Autowired
	private WorkspaceValidation validator;

	@Override
	public TaskList getById(UUID id) {
		return repository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Task List not found"));
	}

	@Override
	public TaskListResp createList(TaskListReq taskList) {
		Space space = spaceService.getById(taskList.getSpaceId());
		validator.requireContributor(space.getWorkspace().getId());
		TaskList newTaskList = mapper.dtoToEntity(taskList);
		if (taskList.getFolderId() != null) {
			Folder folder = folderService.getFolderById(taskList.getFolderId());
			if (!folder.getSpace().getId().equals(space.getId())) {
				throw new ValidationException("The folder must be in the same space");
			}
			newTaskList.setFolder(folder);
		}
		newTaskList.setSpace(space);
		return mapper.entityToDto(repository.save(newTaskList));
	}

	@Override
	public TaskListResp updateList(UUID id, TaskListReq dto) {
		TaskList exisitentTaskList = getById(id);
		validator.requireContributor(exisitentTaskList.getSpace().getWorkspace().getId());
		return null;
	}

	@Override
	public void deleteList(UUID id) {
		TaskList exisitentTaskList = getById(id);
		validator.requireContributor(exisitentTaskList.getSpace().getWorkspace().getId());
		repository.delete(exisitentTaskList);
	}

	@Override
	public List<TaskListResp> getAllListsBySpace(UUID spaceId) {
		validator.requireMember(spaceService.getById(spaceId).getWorkspace().getId());
		return mapper.entitiesToDto(repository.findBySpaceId(spaceId));
	}

	@Override
	public List<TaskListResp> getAllListsByFolder(UUID folderId) {
		validator.requireMember(folderService.getFolderById(folderId).getSpace().getWorkspace().getId());
		return mapper.entitiesToDto(repository.findByFolderId(folderId));
	}

	@Override
	public List<TaskListResp> searchLists(UUID spaceId, String name) {
		validator.requireMember(spaceService.getById(spaceId).getWorkspace().getId());
		return mapper.entitiesToDto(repository.findBySpaceIdAndNameContainingIgnoreCase(spaceId, name));
	}

	@Override
	public TaskListResp getListById(UUID id) {
		TaskList taskList = getById(id);
		validator.requireMember(taskList.getSpace().getWorkspace().getId());
		return mapper.entityToDto(taskList);
	}
}
