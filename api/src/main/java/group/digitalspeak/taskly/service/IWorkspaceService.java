package group.digitalspeak.taskly.service;

import java.util.List;
import java.util.UUID;

import group.digitalspeak.taskly.dto.request.WorkspaceReq;
import group.digitalspeak.taskly.dto.response.WorkspaceResp;
import group.digitalspeak.taskly.model.entity.Workspace;
import group.digitalspeak.taskly.model.entity.enums.WorkspaceRole;

public interface IWorkspaceService {
	WorkspaceResp createWorkspace(WorkspaceReq workspace);

	WorkspaceResp updateWorkspace(UUID id, WorkspaceReq workspace);

	void deleteWorkspace(UUID id);

	WorkspaceResp getWorkspace(UUID id);

	Workspace getWorkspaceById(UUID id);

	List<WorkspaceResp> getAllWorkspaces();

	List<WorkspaceResp> searchWorkspacesByName(String name);

	WorkspaceResp addMemberToWorkspace(UUID workspaceId, UUID userId, WorkspaceRole role);

	void removeMemberFromWorkspace(UUID workspaceId, UUID userId);

	WorkspaceResp getWorkspaceByOwner(UUID id);

	List<WorkspaceResp> getAllWorkspacesByUser();

}
