package group.digitalspeak.taskly.vallidation;

import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import group.digitalspeak.taskly.dto.request.WorkspaceReq;
import group.digitalspeak.taskly.model.entity.Workspace;
import group.digitalspeak.taskly.model.entity.enums.WorkspaceRole;
import group.digitalspeak.taskly.repository.WorkspaceMemberRepository;
import group.digitalspeak.taskly.service.IAuthClientService;
import jakarta.servlet.ServletRequest;
import jakarta.validation.ValidationException;

@Component
public class WorkspaceValidation {

	@Autowired
	private IAuthClientService authService;

	@Autowired
	private WorkspaceMemberRepository memberRepository;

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

	public void validateWorkspacePermissions(Workspace workspace, ServletRequest servletRequest) {
		UUID currentUserId = authService.getCurrentUserId(servletRequest);

		// Check if user is the creator
		if (workspace.getCreatorId().equals(currentUserId)) {
			return;
		}

		// Check if user is admin or owner
		boolean isAdminOrOwner = memberRepository.findByWorkspaceIdAndUserId(workspace.getId(), currentUserId)
				.map(member -> member.getRole() == WorkspaceRole.ADMIN || member.getRole() == WorkspaceRole.OWNER)
				.orElse(false);

		if (!isAdminOrOwner) {
			throw new ValidationException("You don't have permission to update this workspace");
		}
	}

	public void validateWorkspaceOwnership(Workspace workspace, ServletRequest servletRequest) {
		UUID currentUserId = authService.getCurrentUserId(servletRequest);

		// Check if user is the creator
		if (!workspace.getCreatorId().equals(currentUserId)) {
			// Check if the user is an owner (not just the creator)
			boolean isOwner = memberRepository.findByWorkspaceIdAndUserId(workspace.getId(), currentUserId)
					.map(member -> member.getRole() == WorkspaceRole.OWNER).orElse(false);

			if (!isOwner) {
				throw new ValidationException("Only the workspace owner can delete the workspace");
			}
		}
	}

	public void validateWorkspaceAccess(Workspace workspace, ServletRequest servletRequest) {
		UUID currentUserId = authService.getCurrentUserId(servletRequest);

		// Check if user is the creator
		if (workspace.getCreatorId().equals(currentUserId)) {
			return;
		}

		// Check if user is a member
		boolean isMember = memberRepository.findByWorkspaceIdAndUserId(workspace.getId(), currentUserId).isPresent();

		if (!isMember) {
			throw new ValidationException("You don't have access to this workspace");
		}
	}

	public void validateWorkspaceManagementPermissions(Workspace workspace, ServletRequest servletRequest) {
		UUID currentUserId = authService.getCurrentUserId(servletRequest);

		// Check if user is the creator
		if (workspace.getCreatorId().equals(currentUserId)) {
			return;
		}

		// Check if user is admin or owner
		boolean canManageMembers = memberRepository.findByWorkspaceIdAndUserId(workspace.getId(), currentUserId)
				.map(member -> member.getRole() == WorkspaceRole.ADMIN || member.getRole() == WorkspaceRole.OWNER)
				.orElse(false);

		if (!canManageMembers) {
			throw new ValidationException("You don't have permission to manage members in this workspace");
		}
	}
}
