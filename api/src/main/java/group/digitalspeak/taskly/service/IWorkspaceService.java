package group.digitalspeak.taskly.service;

import java.util.List;
import java.util.UUID;

import group.digitalspeak.taskly.model.entity.Workspace;
import group.digitalspeak.taskly.model.entity.enums.WorkspaceRole;

public interface IWorkspaceService {
	Workspace createWorkspace(Workspace workspace);

	Workspace updateWorkspace(UUID id, Workspace workspace);

	void deleteWorkspace(UUID id);

	Workspace getWorkspaceById(UUID id);

	List<Workspace> getAllWorkspaces();

	List<Workspace> searchWorkspacesByName(String name);

	Workspace addMemberToWorkspace(UUID workspaceId, UUID userId, WorkspaceRole role);

	void removeMemberFromWorkspace(UUID workspaceId, UUID userId);
}
