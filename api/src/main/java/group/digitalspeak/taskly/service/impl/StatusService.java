package group.digitalspeak.taskly.service.impl;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.function.Function;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.rest.webmvc.ResourceNotFoundException;
import org.springframework.stereotype.Service;

import group.digitalspeak.taskly.dto.request.OrderedStatusReq;
import group.digitalspeak.taskly.dto.request.StatusReq;
import group.digitalspeak.taskly.dto.response.StatusResp;
import group.digitalspeak.taskly.mapper.StatusMapper;
import group.digitalspeak.taskly.model.entity.Space;
import group.digitalspeak.taskly.model.entity.Status;
import group.digitalspeak.taskly.model.entity.TaskType;
import group.digitalspeak.taskly.repository.StatusRepository;
import group.digitalspeak.taskly.service.ISpaceService;
import group.digitalspeak.taskly.service.IStatusService;
import group.digitalspeak.taskly.service.ITaskTypeService;

@Service
public class StatusService implements IStatusService {

	@Autowired
	private StatusRepository repository;

	@Autowired
	private ISpaceService spaceService;

	@Autowired
	private ITaskTypeService taskTypeService;

	@Autowired
	private StatusMapper mapper;

	@Override
	public Status getById(UUID id) {
		return repository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Status not found"));
	}

	@Override
	public StatusResp createStatus(StatusReq status) {
		Status newStatus = mapper.dtoToEntity(status);

		if (status.getSpaceId() != null) {
			Space space = spaceService.getById(status.getSpaceId());
			newStatus.setSpace(space);
		}

		if (status.getTypeId() != null) {
			TaskType taskType = taskTypeService.getById(status.getTypeId());
			newStatus.setType(taskType);
		}

		return mapper.entityToDto(repository.save(newStatus));

	}

	@Override
	public StatusResp updateStatus(UUID id, StatusReq status) {
		Status existingStatus = getById(id);

		Status updatedStatus = mapper.dtoToEntity(status);
		if (status.getSpaceId() != null) {
			Space space = spaceService.getById(status.getSpaceId());
			updatedStatus.setSpace(space);
		}

		if (status.getTypeId() != null) {
			TaskType taskType = taskTypeService.getById(status.getTypeId());
			updatedStatus.setType(taskType);
		}

		updatedStatus.setId(existingStatus.getId());

		return mapper.entityToDto(repository.save(updatedStatus));
	}

	@Override
	public void deleteStatus(UUID id) {
		Status status = getById(id);
		repository.delete(status);
	}

	@Override
	public StatusResp getStatusById(UUID id) {
		Status status = getById(id);
		return mapper.entityToDto(status);
	}

	@Override
	public List<StatusResp> getAllStatusesBySpace(UUID spaceId) {
		return mapper.entitiesToDto(repository.findBySpaceId(spaceId));
	}

	@Override
	public List<StatusResp> getStatusesByType(UUID typeId) {
		return mapper.entitiesToDto(repository.findByTypeId(typeId));
	}

	@Override
	public List<StatusResp> getAllStatusesBySpaceAndType(UUID spaceId, UUID typeId) {
		return mapper.entitiesToDto(repository.findBySpaceIdAndTypeId(spaceId, typeId));
	}

	@Override
	public void reorderStatuses(UUID spaceId, OrderedStatusReq statusReq) {
		List<UUID> orderedStatusIds = statusReq.getOrderedStatusIds();
		List<Status> statuses = repository.findAllById(orderedStatusIds);

		Map<UUID, Status> statusMap = statuses.stream().collect(Collectors.toMap(Status::getId, Function.identity()));
		List<Status> reorderedStatuses = new ArrayList<>();

		for (UUID id : orderedStatusIds) {
			Status s = statusMap.get(id);
			if (s != null) {
				reorderedStatuses.add(s);
			} else {
				System.err.println("Warning: Status with ID " + id + " not found.");
			}
		}

		for (int i = 0; i < reorderedStatuses.size(); i++) {
			reorderedStatuses.get(i).setOrderIndex(i);
		}
		repository.saveAll(reorderedStatuses);
	}

	@Override
	public List<StatusResp> getBySpaceIdOrderByOrderIndexAsc(UUID spaceId) {
		return mapper.entitiesToDto(repository.findBySpaceIdOrderByOrderIndexAsc(spaceId));
	}

}
