package group.digitalspeak.taskly.service;

import java.util.List;
import java.util.UUID;

import group.digitalspeak.taskly.model.entity.WorkspaceMember;
import group.digitalspeak.taskly.model.entity.enums.WorkspaceRole;

public interface IWorkspaceMemberService {
	WorkspaceMember addMemberToWorkspace(UUID workspaceId, UUID userId, WorkspaceRole role);

	void removeMemberFromWorkspace(UUID workspaceId, UUID userId);

	WorkspaceMember updateMemberRole(UUID workspaceId, UUID userId, WorkspaceRole newRole);

	List<WorkspaceMember> getAllMembersOfWorkspace(UUID workspaceId);

	WorkspaceMember getMemberOfWorkspace(UUID workspaceId, UUID memberId);

	boolean isUserWorkspaceAdmin(UUID workspaceId, UUID userId);
}