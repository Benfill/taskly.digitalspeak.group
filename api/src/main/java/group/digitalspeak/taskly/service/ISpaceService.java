package group.digitalspeak.taskly.service;

import java.util.List;
import java.util.UUID;

import group.digitalspeak.taskly.dto.request.SpaceReq;
import group.digitalspeak.taskly.dto.response.SpaceResp;

public interface ISpaceService {
	SpaceResp createSpace(SpaceReq space);

	SpaceResp updateSpace(UUID id, SpaceReq space);

	void deleteSpace(UUID id);

	SpaceResp getSpaceById(UUID id);

	List<SpaceResp> getAllSpaces(UUID workspaceId);

	List<SpaceResp> getAllSpacesByWorkspace(UUID workspaceId);

	List<SpaceResp> searchSpacesInWorkspace(UUID workspaceId, String name);
}
