package group.digitalspeak.taskly.service.impl;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.rest.webmvc.ResourceNotFoundException;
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

	private WorkspaceMember getMemberById(UUID workspaceId, UUID id) {
		return memberRepository.findByWorkspaceIdAndUserId(workspaceId, id)
				.orElseThrow(() -> new ValidationException("User is not a member of this workspace"));
	}

	@Override
	@Transactional
	public WorkspaceMember addMemberToWorkspace(UUID workspaceId, UUID userId, WorkspaceRole role) {
		if (workspaceId == null) {
			throw new ValidationException("Workspace ID cannot be null");
		}

		if (userId == null) {
			throw new ValidationException("User ID cannot be null");
		}

		if (role == null) {
			throw new ValidationException("Role cannot be null");
		}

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

		return memberRepository.save(member);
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
		WorkspaceMember member = getMemberById(workspaceId, userId);

		// Check if the user is the owner
		if (member.getRole() == WorkspaceRole.OWNER) {
			throw new ValidationException("Cannot remove the workspace owner");
		}

		// Remove the member
		memberRepository.delete(member);
	}

	@Override
	@Transactional
	public WorkspaceMember updateMemberRole(UUID workspaceId, UUID userId, WorkspaceRole newRole) {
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
		WorkspaceMember member = getMemberById(workspaceId, userId);

		// Check if trying to change the owner's role
		if (member.getRole() == WorkspaceRole.OWNER) {
			throw new ValidationException("Cannot change the workspace owner's role");
		}

		// Update the role
		member.setRole(newRole);

		return memberRepository.save(member);
	}

	@Override
	public List<WorkspaceMember> getAllMembersOfWorkspace(UUID workspaceId) {
		if (workspaceId == null) {
			throw new ValidationException("Workspace ID cannot be null");
		}

		// Check if workspace exists
		if (!workspaceRepository.existsById(workspaceId)) {
			throw new ResourceNotFoundException("Workspace not found with id: " + workspaceId);
		}

		return memberRepository.findByWorkspaceId(workspaceId);
	}

	@Override
	public boolean isUserWorkspaceAdmin(UUID workspaceId, UUID userId) {
		if (workspaceId == null || userId == null) {
			return false;
		}

		return memberRepository.findByWorkspaceIdAndUserId(workspaceId, userId).map(member -> {
			WorkspaceRole role = member.getRole();
			return role == WorkspaceRole.ADMIN || role == WorkspaceRole.OWNER;
		}).orElse(false);
	}

	@Override
	public WorkspaceMember getMemberOfWorkspace(UUID workspaceId, UUID memberId) {
		return getMemberById(workspaceId, memberId);
	}
}
