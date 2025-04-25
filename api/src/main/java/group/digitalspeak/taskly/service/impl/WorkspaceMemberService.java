package group.digitalspeak.taskly.service.impl;

import java.util.List;
import java.util.UUID;

import group.digitalspeak.taskly.model.entity.WorkspaceMember;
import group.digitalspeak.taskly.model.entity.enums.WorkspaceRole;
import group.digitalspeak.taskly.service.IWorkspaceMemberService;

public class WorkspaceMemberService implements IWorkspaceMemberService {

	@Override
	public WorkspaceMember addMemberToWorkspace(UUID workspaceId, UUID userId, WorkspaceRole role) {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public void removeMemberFromWorkspace(UUID workspaceId, UUID userId) {
		// TODO Auto-generated method stub

	}

	@Override
	public WorkspaceMember updateMemberRole(UUID workspaceId, UUID userId, WorkspaceRole newRole) {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public List<WorkspaceMember> getAllMembersOfWorkspace(UUID workspaceId) {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public boolean isUserWorkspaceAdmin(UUID workspaceId, UUID userId) {
		// TODO Auto-generated method stub
		return false;
	}

}
