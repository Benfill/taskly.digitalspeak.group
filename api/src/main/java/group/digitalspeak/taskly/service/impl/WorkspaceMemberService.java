package group.digitalspeak.taskly.service.impl;

import org.springframework.security.access.AccessDeniedException;
import group.digitalspeak.taskly.vallidation.WorkspaceValidation;
import group.digitalspeak.taskly.service.IAuthClientService;
import group.digitalspeak.taskly.mapper.WorkspaceMemberMapper;
import group.digitalspeak.taskly.dto.response.WorkspaceMemberResp;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import group.digitalspeak.taskly.exception.ResourceNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import group.digitalspeak.taskly.model.entity.User;
import group.digitalspeak.taskly.model.entity.Workspace;
import group.digitalspeak.taskly.model.entity.WorkspaceMember;
import group.digitalspeak.taskly.model.entity.enums.WorkspaceRole;
import group.digitalspeak.taskly.repository.UserRepository;
import group.digitalspeak.taskly.repository.WorkspaceMemberRepository;
import group.digitalspeak.taskly.repository.WorkspaceRepository;
import group.digitalspeak.taskly.service.IWorkspaceMemberService;
import jakarta.validation.ValidationException;

@Service
public class WorkspaceMemberService implements IWorkspaceMemberService {

	@Autowired
	private WorkspaceMemberRepository memberRepository;

	@Autowired
	private WorkspaceRepository workspaceRepository;

	@Autowired
	private UserRepository userRepository;

	@Autowired
	private WorkspaceValidation validator;

	@Autowired
	private WorkspaceMemberMapper mapper;

	@Autowired
	private IAuthClientService authService;

	@Override
	@Transactional
	public WorkspaceMemberResp addMemberToWorkspace(UUID workspaceId, UUID userId, WorkspaceRole role) {
		if (workspaceId == null) {
			throw new ValidationException("Workspace ID cannot be null");
		}

		if (userId == null) {
			throw new ValidationException("User ID cannot be null");
		}

		if (role == null) {
			throw new ValidationException("Role cannot be null");
		}

		requireAssignableRole(validator.requireManager(workspaceId), role);

		// Check if user and workspace exist
		User user = userRepository.findById(userId)
				.orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + userId));

		Workspace workspace = workspaceRepository.findById(workspaceId)
				.orElseThrow(() -> new ResourceNotFoundException("Workspace not found with id: " + workspaceId));

		// Check if user is already a member
		if (memberRepository.findByWorkspaceIdAndUserId(workspaceId, userId).isPresent()) {
			throw new ValidationException("User is already a member of this workspace");
		}

		// Create new member
		WorkspaceMember member = new WorkspaceMember();
		member.setUser(user);
		member.setWorkspace(workspace);
		member.setRole(role);
		member.setJoinedAt(LocalDateTime.now());

		return mapper.entityToDto(memberRepository.save(member));
	}

	@Override
	@Transactional
	public void removeMemberFromWorkspace(UUID workspaceId, UUID userId) {
		if (workspaceId == null) {
			throw new ValidationException("Workspace ID cannot be null");
		}

		if (userId == null) {
			throw new ValidationException("User ID cannot be null");
		}

		// Find the member
		WorkspaceMember member = memberRepository.findByWorkspaceIdAndUserId(workspaceId, userId)
				.orElseThrow(() -> new ValidationException("User is not a member of this workspace"));

		// Members may leave. Removing someone else needs a manager.
		if (!userId.equals(authService.getCurrentUserId())) {
			requireCanManage(validator.requireManager(workspaceId), member);
		}

		// Check if the user is the owner
		if (member.getRole() == WorkspaceRole.OWNER) {
			throw new ValidationException("Cannot remove the workspace owner");
		}

		// Remove the member
		memberRepository.delete(member);
	}

	@Override
	@Transactional
	public WorkspaceMemberResp updateMemberRole(UUID workspaceId, UUID userId, WorkspaceRole newRole) {
		if (workspaceId == null) {
			throw new ValidationException("Workspace ID cannot be null");
		}

		if (userId == null) {
			throw new ValidationException("User ID cannot be null");
		}

		if (newRole == null) {
			throw new ValidationException("New role cannot be null");
		}

		// Find the member
		WorkspaceMember member = memberRepository.findByWorkspaceIdAndUserId(workspaceId, userId)
				.orElseThrow(() -> new ValidationException("User is not a member of this workspace"));

		WorkspaceRole currentUserRole = validator.requireManager(workspaceId);
		requireCanManage(currentUserRole, member);
		requireAssignableRole(currentUserRole, newRole);

		// Check if trying to change the owner's role
		if (member.getRole() == WorkspaceRole.OWNER) {
			throw new ValidationException("Cannot change the workspace owner's role");
		}

		// Update the role
		member.setRole(newRole);

		return mapper.entityToDto(memberRepository.save(member));
	}

	@Override
	public List<WorkspaceMemberResp> getAllMembersOfWorkspace(UUID workspaceId) {
		if (workspaceId == null) {
			throw new ValidationException("Workspace ID cannot be null");
		}

		validator.requireMember(workspaceId);

		// Check if workspace exists
		if (!workspaceRepository.existsById(workspaceId)) {
			throw new ResourceNotFoundException("Workspace not found with id: " + workspaceId);
		}

		return mapper.entitiesToDto(memberRepository.findByWorkspaceId(workspaceId));
	}

	@Override
	public boolean isUserWorkspaceAdmin(UUID workspaceId, UUID userId) {
		if (workspaceId == null || userId == null) {
			return false;
		}

		validator.requireMember(workspaceId);

		return memberRepository.findByWorkspaceIdAndUserId(workspaceId, userId).map(member -> {
			WorkspaceRole role = member.getRole();
			return role == WorkspaceRole.ADMIN || role == WorkspaceRole.OWNER;
		}).orElse(false);
	}

	/** Ownership is set when the workspace is created. Only the owner appoints admins. */
	private void requireAssignableRole(WorkspaceRole currentUserRole, WorkspaceRole role) {
		if (role == WorkspaceRole.OWNER) {
			throw new AccessDeniedException("The owner role cannot be assigned");
		}
		if (role == WorkspaceRole.ADMIN && currentUserRole != WorkspaceRole.OWNER) {
			throw new AccessDeniedException("Only the workspace owner can appoint an admin");
		}
	}

	private void requireCanManage(WorkspaceRole currentUserRole, WorkspaceMember member) {
		if (member.getRole() == WorkspaceRole.ADMIN && currentUserRole != WorkspaceRole.OWNER) {
			throw new AccessDeniedException("Only the workspace owner can manage an admin");
		}
	}
}
