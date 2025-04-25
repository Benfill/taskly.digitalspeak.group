package group.digitalspeak.taskly.vallidation;

import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import group.digitalspeak.taskly.dto.request.WorkspaceReq;
import group.digitalspeak.taskly.model.entity.Workspace;
import group.digitalspeak.taskly.model.entity.enums.WorkspaceRole;
import group.digitalspeak.taskly.service.IAuthService;
import jakarta.validation.ValidationException;

@Component
public class WorkspaceValidation {

	@Autowired
	public IAuthService authService;

	public void validateWorkspace(WorkspaceReq workspace) {
		if (workspace == null) {
			throw new ValidationException("Workspace cannot be null");
		}

		if (workspace.getName() == null || workspace.getName().trim().isEmpty()) {
			throw new ValidationException("Workspace name cannot be empty");
		}

		if (workspace.getName().length() < 3 || workspace.getName().length() > 50) {
			throw new ValidationException("Workspace name must be between 3 and 50 characters");
		}
	}

	public void validateWorkspacePermissions(Workspace workspace) {
		UUID currentUserId = authService.getCurrentUserId();

		boolean isOwnerOrAdmin = workspace.getCreatorId().equals(currentUserId) || (workspace.getMembers() != null
				&& workspace.getMembers().stream().anyMatch(member -> member.getUserId().equals(currentUserId)
						&& (member.getRole() == WorkspaceRole.ADMIN || member.getRole() == WorkspaceRole.OWNER)));

		if (!isOwnerOrAdmin) {
			throw new ValidationException("You don't have permission to update this workspace");
		}
	}

	public void validateWorkspaceOwnership(Workspace workspace) {
		UUID currentUserId = authService.getCurrentUserId();

		if (!workspace.getCreatorId().equals(currentUserId)) {
			throw new ValidationException("Only the workspace owner can delete the workspace");
		}
	}

	public void validateWorkspaceAccess(Workspace workspace) {
		UUID currentUserId = authService.getCurrentUserId();

		boolean hasMemberAccess = workspace.getCreatorId().equals(currentUserId) || (workspace.getMembers() != null
				&& workspace.getMembers().stream().anyMatch(member -> member.getUserId().equals(currentUserId)));

		if (!hasMemberAccess) {
			throw new ValidationException("You don't have access to this workspace");
		}
	}

	public void validateWorkspaceManagementPermissions(Workspace workspace) {
		UUID currentUserId = authService.getCurrentUserId();

		boolean canManageMembers = workspace.getCreatorId().equals(currentUserId) || (workspace.getMembers() != null
				&& workspace.getMembers().stream().anyMatch(member -> member.getUserId().equals(currentUserId)
						&& (member.getRole() == WorkspaceRole.ADMIN || member.getRole() == WorkspaceRole.OWNER)));

		if (!canManageMembers) {
			throw new ValidationException("You don't have permission to manage members in this workspace");
		}
	}
}
