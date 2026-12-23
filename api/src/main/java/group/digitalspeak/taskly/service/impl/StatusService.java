package group.digitalspeak.taskly.service.impl;

import jakarta.validation.ValidationException;
import org.springframework.security.access.AccessDeniedException;
import group.digitalspeak.taskly.vallidation.WorkspaceValidation;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.function.Function;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import group.digitalspeak.taskly.exception.ResourceNotFoundException;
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
	private WorkspaceValidation validator;

	@Autowired
	private StatusMapper mapper;

	@Override
	public Status getById(UUID id) {
		return repository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Status not found"));
	}

	@Override
	public StatusResp createStatus(StatusReq status) {
		if (status.getSpaceId() == null) {
			throw new ValidationException("Space id is required");
		}
		Space space = spaceService.getById(status.getSpaceId());
		validator.requireContributor(space.getWorkspace().getId());

		Status newStatus = mapper.dtoToEntity(status);
		newStatus.setSpace(space);

		if (status.getTypeId() != null) {
			TaskType taskType = taskTypeService.getById(status.getTypeId());
			newStatus.setType(taskType);
		}

		return mapper.entityToDto(repository.save(newStatus));
	}

	@Override
	public StatusResp updateStatus(UUID id, StatusReq status) {
		Status existingStatus = getById(id);
		validator.requireContributor(workspaceIdOf(existingStatus));

		if (status.getSpaceId() != null) {
			Space space = spaceService.getById(status.getSpaceId());
			validator.requireContributor(space.getWorkspace().getId());
			existingStatus.setSpace(space);
		}

		if (status.getTypeId() != null) {
			TaskType taskType = taskTypeService.getById(status.getTypeId());
			existingStatus.setType(taskType);
		}

		mapper.updateEntity(status, existingStatus);

		return mapper.entityToDto(repository.save(existingStatus));
	}

	@Override
	public void deleteStatus(UUID id) {
		Status status = getById(id);
		validator.requireContributor(workspaceIdOf(status));
		repository.delete(status);
	}

	@Override
	public StatusResp getStatusById(UUID id) {
		Status status = getById(id);
		validator.requireMember(workspaceIdOf(status));
		return mapper.entityToDto(status);
	}

	@Override
	public List<StatusResp> getAllStatusesBySpace(UUID spaceId) {
		requireSpaceMember(spaceId);
		return mapper.entitiesToDto(repository.findBySpaceId(spaceId));
	}

	@Override
	public List<StatusResp> getAllStatusesBySpaceAndType(UUID spaceId, UUID typeId) {
		requireSpaceMember(spaceId);
		return mapper.entitiesToDto(repository.findBySpaceIdAndTypeId(spaceId, typeId));
	}

	@Override
	public void reorderStatuses(UUID spaceId, OrderedStatusReq statusReq) {
		validator.requireContributor(spaceService.getById(spaceId).getWorkspace().getId());

		List<UUID> orderedStatusIds = statusReq.getOrderedStatusIds();
		Map<UUID, Status> statusMap = repository.findAllById(orderedStatusIds).stream()
				.collect(Collectors.toMap(Status::getId, Function.identity()));

		for (int i = 0; i < orderedStatusIds.size(); i++) {
			Status status = statusMap.get(orderedStatusIds.get(i));
			if (status == null || status.getSpace() == null || !spaceId.equals(status.getSpace().getId())) {
				throw new ValidationException("Every status must belong to the space");
			}
			status.setOrderIndex(i);
		}

		repository.saveAll(statusMap.values());
	}

	@Override
	public List<StatusResp> getBySpaceIdOrderByOrderIndexAsc(UUID spaceId) {
		requireSpaceMember(spaceId);
		return mapper.entitiesToDto(repository.findBySpaceIdOrderByOrderIndexAsc(spaceId));
	}

	private void requireSpaceMember(UUID spaceId) {
		validator.requireMember(spaceService.getById(spaceId).getWorkspace().getId());
	}

	/** Older statuses may have no space, so nobody can be authorized on them. */
	private UUID workspaceIdOf(Status status) {
		if (status.getSpace() == null) {
			throw new AccessDeniedException("This status does not belong to a workspace");
		}
		return status.getSpace().getWorkspace().getId();
	}
}
