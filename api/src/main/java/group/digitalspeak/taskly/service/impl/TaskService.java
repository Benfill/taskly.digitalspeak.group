package group.digitalspeak.taskly.service.impl;

import group.digitalspeak.taskly.service.IAuthClientService;
import group.digitalspeak.taskly.service.IStatusService;
import java.util.ArrayList;
import group.digitalspeak.taskly.vallidation.WorkspaceValidation;
import java.util.List;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import group.digitalspeak.taskly.exception.ResourceNotFoundException;
import org.springframework.stereotype.Service;

import group.digitalspeak.taskly.dto.request.TaskDateDto;
import group.digitalspeak.taskly.dto.request.TaskReq;
import group.digitalspeak.taskly.dto.request.TypeAssignmentReq;
import group.digitalspeak.taskly.dto.response.GlobalResp;
import group.digitalspeak.taskly.dto.response.TaskResp;
import group.digitalspeak.taskly.mapper.TaskMapper;
import group.digitalspeak.taskly.model.entity.Status;
import group.digitalspeak.taskly.model.entity.Tag;
import group.digitalspeak.taskly.model.entity.Task;
import group.digitalspeak.taskly.model.entity.TaskList;
import group.digitalspeak.taskly.model.entity.TaskType;
import group.digitalspeak.taskly.model.entity.User;
import group.digitalspeak.taskly.repository.TaskRepository;
import group.digitalspeak.taskly.service.ITagService;
import group.digitalspeak.taskly.service.ITaskListService;
import group.digitalspeak.taskly.service.ITaskService;
import group.digitalspeak.taskly.service.ITaskTypeService;
import group.digitalspeak.taskly.service.IUserService;
import jakarta.validation.ValidationException;

@Service
public class TaskService implements ITaskService {

	@Autowired
	private TaskRepository repository;

	@Autowired
	private TaskMapper mapper;

	@Autowired
	private ITagService tagService;

	@Autowired
	private IUserService userService;

	@Autowired
	private ITaskListService taskListService;

	@Autowired
	private ITaskTypeService typeService;

	@Autowired
	private IStatusService statusService;

	@Autowired
	private IAuthClientService authService;

	@Autowired
	private WorkspaceValidation validator;

	public Task getById(UUID id) {
		return repository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Task not found"));
	}

	@Override
	public TaskResp createTask(TaskReq dto) {
		if (dto.getTaskListId() == null) {
			throw new ValidationException("Task list id is required");
		}
		if (dto.getTypeId() == null) {
			throw new ValidationException("Task type id is required");
		}

		TaskList taskList = taskListService.getById(dto.getTaskListId());
		UUID workspaceId = taskList.getSpace().getWorkspace().getId();
		validator.requireContributor(workspaceId);

		Task newTask = mapper.dtoToEntity(dto);
		if (dto.getParentId() != null) {
			newTask.setParent(getInWorkspace(dto.getParentId(), workspaceId));
		}
		newTask.setTaskList(taskList);
		newTask.setType(typeService.getById(dto.getTypeId()));

		return mapper.entityToDto(repository.save(newTask));
	}

	@Override
	public TaskResp updateTask(UUID id, TaskReq req) {
		Task existingTask = getForUpdate(id);
		UUID workspaceId = workspaceIdOf(existingTask);

		if (req.getTaskListId() != null) {
			TaskList taskList = taskListService.getById(req.getTaskListId());
			if (!workspaceId.equals(taskList.getSpace().getWorkspace().getId())) {
				throw new ValidationException("The task list must be in the same workspace");
			}
			existingTask.setTaskList(taskList);
		}
		if (req.getParentId() != null) {
			if (req.getParentId().equals(id)) {
				throw new ValidationException("A task cannot be its own parent");
			}
			existingTask.setParent(getInWorkspace(req.getParentId(), workspaceId));
		}
		if (req.getTypeId() != null) {
			existingTask.setType(typeService.getById(req.getTypeId()));
		}

		mapper.updateEntity(req, existingTask);

		return mapper.entityToDto(repository.save(existingTask));
	}

	@Override
	public void deleteTask(UUID id) {
		repository.delete(getForUpdate(id));
	}

	@Override
	public TaskResp getTaskById(UUID id) {
		Task task = getById(id);
		validator.requireMember(workspaceIdOf(task));
		return mapper.entityToDto(task);
	}

	@Override
	public List<TaskResp> getAllTasksByList(UUID listId) {
		validator.requireMember(taskListService.getById(listId).getSpace().getWorkspace().getId());
		return mapper.entitiesToDto(repository.findByListId(listId));
	}

	@Override
	public TaskResp assignTaskToUser(UUID taskId, UUID userId) {
		Task task = getForUpdate(taskId);
		if (!validator.isMember(workspaceIdOf(task), userId)) {
			throw new ValidationException("The user is not a member of this workspace");
		}

		List<User> assignees = assigneesWithout(task, userId);
		assignees.add(userService.getUserById(userId));
		task.setAssignees(assignees);

		return mapper.entityToDto(repository.save(task));
	}

	@Override
	public TaskResp unassignTaskFromUser(UUID taskId, UUID userId) {
		Task task = getForUpdate(taskId);
		task.setAssignees(assigneesWithout(task, userId));

		return mapper.entityToDto(repository.save(task));
	}

	@Override
	public TaskResp addTagToTask(UUID taskId, UUID tagId) {
		Task task = getForUpdate(taskId);
		Tag tag = tagService.getById(tagId);
		if (!workspaceIdOf(task).equals(tag.getSpace().getWorkspace().getId())) {
			throw new ValidationException("The tag must be in the same workspace");
		}

		List<Tag> tags = new ArrayList<>();
		if (task.getTags() != null) {
			task.getTags().stream().filter(t -> !t.getId().equals(tagId)).forEach(tags::add);
		}
		tags.add(tag);
		task.setTags(tags);

		return mapper.entityToDto(repository.save(task));
	}

	@Override
	public List<TaskResp> searchTasks(String query) {
		return mapper.entitiesToDto(repository.searchByNameForMember(query, authService.getCurrentUserId()));
	}

	@Override
	public TaskResp changeTaskStatus(UUID taskId, Status status) {
		if (status.getId() == null) {
			throw new ValidationException("Status id is required");
		}
		Task task = getForUpdate(taskId);
		Status newStatus = statusService.getById(status.getId());
		if (newStatus.getSpace() == null
				|| !workspaceIdOf(task).equals(newStatus.getSpace().getWorkspace().getId())) {
			throw new ValidationException("The status must be in the same workspace");
		}
		task.setStatus(newStatus);

		return mapper.entityToDto(repository.save(task));
	}

	@Override
	public List<TaskResp> getTasksWithDueDateBetween(TaskDateDto dto) {
		return mapper.entitiesToDto(
				repository.findByDueDateBetweenForMember(dto.getStart(), dto.getEnd(), authService.getCurrentUserId()));
	}

	@Override
	public GlobalResp assignTypeToTask(TypeAssignmentReq req) {
		Task task = getForUpdate(req.getTaskId());
		TaskType type = typeService.getById(req.getTypeId());

		task.setType(type);
		repository.save(task);

		return GlobalResp.builder().message("Task type assigned successfully").build();
	}

	private Task getForUpdate(UUID id) {
		Task task = getById(id);
		validator.requireContributor(workspaceIdOf(task));
		return task;
	}

	private Task getInWorkspace(UUID id, UUID workspaceId) {
		Task task = getById(id);
		if (!workspaceId.equals(workspaceIdOf(task))) {
			throw new ValidationException("The parent task must be in the same workspace");
		}
		return task;
	}

	private UUID workspaceIdOf(Task task) {
		return task.getTaskList().getSpace().getWorkspace().getId();
	}

	private List<User> assigneesWithout(Task task, UUID userId) {
		List<User> assignees = new ArrayList<>();
		if (task.getAssignees() != null) {
			task.getAssignees().stream().filter(u -> !u.getId().equals(userId)).forEach(assignees::add);
		}
		return assignees;
	}
}
