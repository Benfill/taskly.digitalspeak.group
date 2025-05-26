package group.digitalspeak.taskly.service.impl;

import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.rest.webmvc.ResourceNotFoundException;
import org.springframework.stereotype.Service;

import group.digitalspeak.taskly.dto.request.TaskTypeReq;
import group.digitalspeak.taskly.dto.response.TaskTypeResp;
import group.digitalspeak.taskly.mapper.TaskTypeMapper;
import group.digitalspeak.taskly.model.entity.TaskType;
import group.digitalspeak.taskly.repository.TaskTypeRepository;
import group.digitalspeak.taskly.service.ISpaceService;
import group.digitalspeak.taskly.service.ITaskTypeService;

@Service
public class TaskTypeService implements ITaskTypeService {

	@Autowired
	private TaskTypeRepository repository;

	@Autowired
	private ISpaceService spaceService;

	@Autowired
	private TaskTypeMapper mapper;

	@Override
	public TaskTypeResp createTaskType(TaskTypeReq req) {
		TaskType taskType = mapper.dtoToEntity(req);

		return mapper.entityToDto(repository.save(taskType));
	}

	@Override
	public TaskTypeResp updateTaskType(UUID id, TaskTypeReq req) {
		TaskType existingType = getById(id);
		TaskType updatedType = mapper.dtoToEntity(req);

		updatedType.setId(existingType.getId());

		return mapper.entityToDto(repository.save(updatedType));
	}

	@Override
	public void deleteTaskType(UUID id) {
		TaskType taskType = getById(id);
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

}
