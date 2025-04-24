package group.digitalspeak.taskly.service;

import java.util.List;
import java.util.UUID;

import group.digitalspeak.taskly.dto.response.WorkspaceResp;
import group.digitalspeak.taskly.model.entity.Workspace;
import group.digitalspeak.taskly.model.entity.enums.WorkspaceRole;

public interface IWorkspaceService {
	WorkspaceResp createWorkspace(Workspace workspace);

	WorkspaceResp updateWorkspace(UUID id, Workspace workspace);

	void deleteWorkspace(UUID id);

	WorkspaceResp getWorkspaceById(UUID id);

	List<WorkspaceResp> getAllWorkspaces();

	List<WorkspaceResp> searchWorkspacesByName(String name);

	WorkspaceResp addMemberToWorkspace(UUID workspaceId, UUID userId, WorkspaceRole role);

	void removeMemberFromWorkspace(UUID workspaceId, UUID userId);
}
