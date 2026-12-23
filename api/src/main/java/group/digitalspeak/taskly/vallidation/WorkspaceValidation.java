package group.digitalspeak.taskly.vallidation;

import java.util.Optional;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Component;

import group.digitalspeak.taskly.dto.request.WorkspaceReq;
import group.digitalspeak.taskly.model.entity.Workspace;
import group.digitalspeak.taskly.model.entity.WorkspaceMember;
import group.digitalspeak.taskly.model.entity.enums.WorkspaceRole;
import group.digitalspeak.taskly.repository.WorkspaceMemberRepository;
import group.digitalspeak.taskly.service.IAuthClientService;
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

	public void validateWorkspacePermissions(Workspace workspace) {
		requireManager(workspace.getId());
	}

	public void validateWorkspaceOwnership(Workspace workspace) {
		if (requireMember(workspace.getId()) != WorkspaceRole.OWNER) {
			throw new AccessDeniedException("Only the workspace owner can delete the workspace");
		}
	}

	public void validateWorkspaceAccess(Workspace workspace) {
		requireMember(workspace.getId());
	}

	public void validateWorkspaceManagementPermissions(Workspace workspace) {
		requireManager(workspace.getId());
	}

	/** Any member may read. Returns the role of the current user. */
	public WorkspaceRole requireMember(UUID workspaceId) {
		return findRole(workspaceId, authService.getCurrentUserId())
				.orElseThrow(() -> new AccessDeniedException("You don't have access to this workspace"));
	}

	/** Every role except GUEST may change folders, lists, tasks, tags and statuses. */
	public WorkspaceRole requireContributor(UUID workspaceId) {
		WorkspaceRole role = requireMember(workspaceId);
		if (role == WorkspaceRole.GUEST) {
			throw new AccessDeniedException("Guests have read-only access to this workspace");
		}
		return role;
	}

	/** Only OWNER and ADMIN may change the workspace, its spaces and its members. */
	public WorkspaceRole requireManager(UUID workspaceId) {
		WorkspaceRole role = requireMember(workspaceId);
		if (role != WorkspaceRole.OWNER && role != WorkspaceRole.ADMIN) {
			throw new AccessDeniedException("You don't have permission to manage this workspace");
		}
		return role;
	}

	public boolean isMember(UUID workspaceId, UUID userId) {
		return findRole(workspaceId, userId).isPresent();
	}

	private Optional<WorkspaceRole> findRole(UUID workspaceId, UUID userId) {
		return memberRepository.findByWorkspaceIdAndUserId(workspaceId, userId).map(WorkspaceMember::getRole);
	}
}
