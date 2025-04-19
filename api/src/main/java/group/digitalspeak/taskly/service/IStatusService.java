package group.digitalspeak.taskly.service;

import java.util.List;
import java.util.UUID;

import group.digitalspeak.taskly.model.entity.Status;
import group.digitalspeak.taskly.model.entity.enums.StatusType;

public interface IStatusService {
	Status createStatus(UUID spaceId, Status status);

	Status updateStatus(UUID id, Status status);

	void deleteStatus(UUID id);

	Status getStatusById(UUID id);

	List<Status> getAllStatusesBySpace(UUID spaceId);

	List<Status> getStatusesByType(UUID spaceId, StatusType type);

	void reorderStatuses(UUID spaceId, List<UUID> orderedStatusIds);
}