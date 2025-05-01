package group.digitalspeak.taskly.service.impl;

import java.util.List;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.rest.webmvc.ResourceNotFoundException;
import org.springframework.stereotype.Service;

import group.digitalspeak.taskly.dto.request.TaskDateDto;
import group.digitalspeak.taskly.dto.request.TaskReq;
import group.digitalspeak.taskly.dto.response.TaskResp;
import group.digitalspeak.taskly.mapper.TaskMapper;
import group.digitalspeak.taskly.model.entity.Status;
import group.digitalspeak.taskly.model.entity.Task;
import group.digitalspeak.taskly.repository.TaskRepository;
import group.digitalspeak.taskly.service.ITagService;
import group.digitalspeak.taskly.service.ITaskService;
import group.digitalspeak.taskly.service.IUserService;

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

	private Task getById(UUID id) {
		return repository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Task not found"));
	}

	@Override
	public TaskResp createTask(TaskReq task) {
		return mapper.entityToDto(repository.save(mapper.dtoToEntity(task)));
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
	public List<TaskResp> getSubtasks(UUID parentTaskId) {
		return mapper.entitiesToDto(repository.findBySubTask(parentTaskId));
	}

	@Override
	public TaskResp assignTaskToUser(UUID taskId, UUID userId) {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public TaskResp addTagToTask(UUID taskId, UUID tagId) {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public List<TaskResp> searchTasks(String query) {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public TaskResp changeTaskStatus(UUID taskId, Status status) {
		Task task = getById(taskId);

		task.setStatus(status);

		return mapper.entityToDto(repository.save(task));

	}

	@Override
	public List<TaskResp> getTasksWithDueDateBetween(TaskDateDto dto) {
		// TODO Auto-generated method stub
		return null;
	}

}
