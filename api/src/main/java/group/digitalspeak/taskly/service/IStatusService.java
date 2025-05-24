package group.digitalspeak.taskly.service;

import java.util.List;
import java.util.UUID;

import group.digitalspeak.taskly.dto.request.OrderedStatusReq;
import group.digitalspeak.taskly.dto.request.StatusReq;
import group.digitalspeak.taskly.dto.response.StatusResp;
import group.digitalspeak.taskly.model.entity.Status;

public interface IStatusService {
	StatusResp createStatus(StatusReq status);

	StatusResp updateStatus(UUID id, StatusReq status);

	void deleteStatus(UUID id);

	StatusResp getStatusById(UUID id);

	Status getById(UUID id);

	List<StatusResp> getAllStatusesBySpace(UUID spaceId);

	List<StatusResp> getStatusesByType(UUID typeId);

	List<StatusResp> getAllStatusesBySpaceAndType(UUID spaceId, UUID typeId);

	List<StatusResp> getBySpaceIdOrderByOrderIndexAsc(UUID spaceId);

	void reorderStatuses(UUID spaceId, OrderedStatusReq orderedStatusReq);

}