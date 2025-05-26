package group.digitalspeak.taskly.service.impl;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.rest.webmvc.ResourceNotFoundException;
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

	public Task getById(UUID id) {
		return repository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Task not found"));
	}

	@Override
	public TaskResp createTask(TaskReq dto) {
		Task parent;
		Task newTask = mapper.dtoToEntity(dto);

		if (dto.getTaskListId() == null) {
			throw new ValidationException("Task list id is required");
		}
		if (dto.getParentId() != null) {
			parent = getById(dto.getParentId());
			newTask.setParent(parent);
		}
		TaskType type = typeService.getById(dto.getTypeId());

		TaskList taskList = taskListService.getById(dto.getTaskListId());
		newTask.setTaskList(taskList);
		newTask.setType(type);

		return mapper.entityToDto(newTask);

	}

	@Override
	public TaskResp updateTask(UUID id, TaskReq req) {
		Task existingTask = getById(id);

		Task updatedData = mapper.dtoToEntity(req);

		updatedData.setId(existingTask.getId());

		Task updatedTask = repository.save(updatedData);
		return mapper.entityToDto(updatedTask);
	}

	@Override
	public void deleteTask(UUID id) {
		Task task = getById(id);
		repository.delete(task);

	}

	@Override
	public TaskResp getTaskById(UUID id) {
		return mapper.entityToDto(getById(id));
	}

	@Override
	public List<TaskResp> getAllTasksByList(UUID listId) {
		return mapper.entitiesToDto(repository.findByListId(listId));
	}

	@Override
	public TaskResp getSubtask(UUID parentTaskId) {
		return mapper.entityToDto(repository.findBySubtasksId(parentTaskId));

	}

	@Override
	public TaskResp assignTaskToUser(UUID taskId, UUID userId) {
		User user = userService.getUserById(userId);
		Task task = getById(taskId);

		List<User> assignees = task.getAssignees().stream().filter(u -> !u.getId().equals(user.getId()))
				.collect(Collectors.toList());

		task.setAssignees(assignees);

		assignees.add(user);
		Task updatedTask = repository.save(task);
		return mapper.entityToDto(updatedTask);
	}

	@Override
	public TaskResp unassignTaskFromUser(UUID taskId, UUID userId) {
		User user = userService.getUserById(userId);
		Task task = getById(taskId);

		List<User> assignees = task.getAssignees().stream().filter(u -> !u.getId().equals(user.getId()))
				.collect(Collectors.toList());

		task.setAssignees(assignees);
		Task updatedTask = repository.save(task);
		return mapper.entityToDto(updatedTask);
	}

	@Override
	public TaskResp addTagToTask(UUID taskId, UUID tagId) {
		Task task = getById(taskId);
		Tag tag = tagService.getById(tagId);

		List<Tag> tags = task.getTags();

		tags = task.getTags().stream().filter(u -> !u.getId().equals(tagId)).collect(Collectors.toList());

		tags.add(tag);
		task.setTags(tags);

		return mapper.entityToDto((repository.save(task)));

	}

	@Override
	public List<TaskResp> searchTasks(String query) {
		return mapper.entitiesToDto(repository.findByNameContainingIgnoreCase(query));
	}

	@Override
	public TaskResp changeTaskStatus(UUID taskId, Status status) {
		Task task = getById(taskId);

		task.setStatus(status);

		return mapper.entityToDto(repository.save(task));

	}

	@Override
	public List<TaskResp> getTasksWithDueDateBetween(TaskDateDto dto) {
		return mapper.entitiesToDto(repository.findByDueDateBetween(dto.getStart(), dto.getEnd()));
	}

	@Override
	public GlobalResp assignTypeToTask(TypeAssignmentReq req) {
		Task task = getById(req.getTaskId());
		TaskType type = typeService.getById(req.getTypeId());

		task.setType(type);
		repository.save(task);

		return GlobalResp.builder().message("Task type assigned successfully").build();
	}

}
