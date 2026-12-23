package group.digitalspeak.taskly.service.impl;

import org.springframework.security.access.AccessDeniedException;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import group.digitalspeak.taskly.exception.ResourceNotFoundException;
import org.springframework.stereotype.Service;

import group.digitalspeak.taskly.dto.request.TaskTypeReq;
import group.digitalspeak.taskly.dto.response.TaskTypeResp;
import group.digitalspeak.taskly.mapper.TaskTypeMapper;
import group.digitalspeak.taskly.model.entity.TaskType;
import group.digitalspeak.taskly.repository.TaskTypeRepository;
import group.digitalspeak.taskly.service.IAuthClientService;
import group.digitalspeak.taskly.service.ITaskTypeService;

@Service
public class TaskTypeService implements ITaskTypeService {

	@Autowired
	private TaskTypeRepository repository;

	@Autowired
	private IAuthClientService authService;

	@Autowired
	private TaskTypeMapper mapper;

	@Override
	public TaskTypeResp createTaskType(TaskTypeReq req) {
		TaskType taskType = mapper.dtoToEntity(req);

		taskType.setCreatorId(authService.getCurrentUserId());
		return mapper.entityToDto(repository.save(taskType));
	}

	@Override
	public TaskTypeResp updateTaskType(UUID id, TaskTypeReq req) {
		TaskType existingType = getById(id);
		requireCreator(existingType);
		mapper.updateEntity(req, existingType);

		return mapper.entityToDto(repository.save(existingType));
	}

	@Override
	public void deleteTaskType(UUID id) {
		TaskType taskType = getById(id);
		requireCreator(taskType);
		repository.delete(taskType);

	}

	@Override
	public TaskTypeResp getTaskTypeById(UUID id) {
		return mapper.entityToDto(getById(id));
	}

	@Override
	public TaskType getById(UUID id) {
		return repository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Task type not found"));
	}

	private void requireCreator(TaskType taskType) {
		if (!authService.getCurrentUserId().equals(taskType.getCreatorId())) {
			throw new AccessDeniedException("Only the creator can change this task type");
		}
	}
}
