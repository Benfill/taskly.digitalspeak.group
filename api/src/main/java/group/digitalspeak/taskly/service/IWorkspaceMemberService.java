package group.digitalspeak.taskly.service;

import java.util.List;
import java.util.UUID;

import group.digitalspeak.taskly.dto.response.WorkspaceMemberResp;
import group.digitalspeak.taskly.model.entity.enums.WorkspaceRole;

public interface IWorkspaceMemberService {
	WorkspaceMemberResp addMemberToWorkspace(UUID workspaceId, UUID userId, WorkspaceRole role);

	void removeMemberFromWorkspace(UUID workspaceId, UUID userId);

	WorkspaceMemberResp updateMemberRole(UUID workspaceId, UUID userId, WorkspaceRole newRole);

	List<WorkspaceMemberResp> getAllMembersOfWorkspace(UUID workspaceId);

	boolean isUserWorkspaceAdmin(UUID workspaceId, UUID userId);
}