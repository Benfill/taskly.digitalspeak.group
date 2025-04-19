package group.digitalspeak.taskly.service;

import java.util.List;
import java.util.UUID;

import group.digitalspeak.taskly.model.entity.Space;

public interface ISpaceService {
	Space createSpace(UUID workspaceId, Space space);

	Space updateSpace(UUID id, Space space);

	void deleteSpace(UUID id);

	Space getSpaceById(UUID id);

	List<Space> getAllSpacesByWorkspace(UUID workspaceId);

	List<Space> searchSpacesInWorkspace(UUID workspaceId, String name);
}
