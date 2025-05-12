package group.digitalspeak.taskly.service;

import java.util.List;
import java.util.UUID;

import group.digitalspeak.taskly.dto.request.WorkspaceReq;
import group.digitalspeak.taskly.dto.response.WorkspaceResp;
import group.digitalspeak.taskly.model.entity.enums.WorkspaceRole;
import jakarta.servlet.ServletRequest;

public interface IWorkspaceService {
	WorkspaceResp createWorkspace(WorkspaceReq workspace, ServletRequest req);

	WorkspaceResp updateWorkspace(UUID id, WorkspaceReq workspace, ServletRequest servletRequest);

	void deleteWorkspace(UUID id, ServletRequest servletRequest);

	WorkspaceResp getWorkspaceById(UUID id, ServletRequest servletRequest);

	List<WorkspaceResp> getAllWorkspaces(ServletRequest servletRequest);

	List<WorkspaceResp> searchWorkspacesByName(String name, ServletRequest servletRequest);

	WorkspaceResp addMemberToWorkspace(UUID workspaceId, UUID userId, WorkspaceRole role,
			ServletRequest servletRequest);

	void removeMemberFromWorkspace(UUID workspaceId, UUID userId, ServletRequest servletRequest);

	WorkspaceResp getWorkspaceByOwner(UUID id, ServletRequest servletRequest);
}
