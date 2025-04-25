package group.digitalspeak.taskly.service.impl;

import java.util.List;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.rest.webmvc.ResourceNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import group.digitalspeak.taskly.dto.request.WorkspaceReq;
import group.digitalspeak.taskly.dto.response.WorkspaceResp;
import group.digitalspeak.taskly.mapper.WorkspaceMapper;
import group.digitalspeak.taskly.model.entity.Workspace;
import group.digitalspeak.taskly.model.entity.enums.WorkspaceRole;
import group.digitalspeak.taskly.repository.UserRepository;
import group.digitalspeak.taskly.repository.WorkspaceRepository;
import group.digitalspeak.taskly.service.IAuthService;
import group.digitalspeak.taskly.service.IWorkspaceMemberService;
import group.digitalspeak.taskly.service.IWorkspaceService;
import group.digitalspeak.taskly.vallidation.WorkspaceValidation;
import jakarta.validation.ValidationException;

@Service
public class WorkspaceService implements IWorkspaceService {
	@Autowired
	private WorkspaceRepository workspaceRepository;
	@Autowired
	private UserRepository userRepository;
	@Autowired
	private WorkspaceValidation validator;
	@Autowired
	private WorkspaceMapper mapper;
	@Autowired
	private IAuthService authService;
	@Autowired
	private IWorkspaceMemberService memberService;

	@Override
	@Transactional
	public WorkspaceResp createWorkspace(WorkspaceReq workspace) {
		validator.validateWorkspace(workspace);

		UUID ownerId = authService.getCurrentUserId();

		Workspace savedWorkspace = workspaceRepository.save(workspace);
		savedWorkspace
				.setMembers(memberService.addMemberToWorkspace(savedWorkspace.getId(), ownerId, WorkspaceRole.OWNER));
		return mapper.entityToDto(savedWorkspace);

	}

	@Override
	@Transactional
	public WorkspaceResp updateWorkspace(UUID id, WorkspaceReq workspace) {
		if (id == null) {
			throw new ValidationException("Workspace ID cannot be null");
		}

		Workspace existingWorkspace = workspaceRepository.findById(id)
				.orElseThrow(() -> new ResourceNotFoundException("Workspace not found with id: " + id));

		// Validate permissions
		validator.validateWorkspacePermissions(existingWorkspace);

		// Validate workspace data
		validator.validateWorkspace(workspace);

		// Update workspace properties
		existingWorkspace.setName(workspace.getName());
		existingWorkspace.setDescription(workspace.getDescription());
		// Add other properties as needed

		Workspace updatedWorkspace = workspaceRepository.save(existingWorkspace);
		return mapper.entityToDto(updatedWorkspace);
	}

	@Override
	@Transactional
	public void deleteWorkspace(UUID id) {
		if (id == null) {
			throw new ValidationException("Workspace ID cannot be null");
		}

		Workspace workspace = workspaceRepository.findById(id)
				.orElseThrow(() -> new ResourceNotFoundException("Workspace not found with id: " + id));

		// Validate permissions - only owner can delete
		validator.validateWorkspaceOwnership(workspace);

		workspaceRepository.delete(workspace);
	}

	@Override
	public WorkspaceResp getWorkspaceById(UUID id) {
		if (id == null) {
			throw new ValidationException("Workspace ID cannot be null");
		}

		Workspace workspace = workspaceRepository.findById(id)
				.orElseThrow(() -> new ResourceNotFoundException("Workspace not found with id: " + id));

		// Check if user has access to this workspace
		validator.validateWorkspaceAccess(workspace);

		return mapper.entityToDto(workspace);
	}

	@Override
	public List<WorkspaceResp> getAllWorkspaces() {
		UUID userId = authService.getCurrentUserId();

		// Get all workspaces where the user is a member
		List<Workspace> workspaces = workspaceRepository.findAllByUserId(userId);

		return mapper.entitiesToDto(workspaces);
	}

	@Override
	public List<WorkspaceResp> searchWorkspacesByName(String name) {
		if (name == null || name.trim().isEmpty()) {
			throw new ValidationException("Search name cannot be empty");
		}

		UUID userId = authService.getCurrentUserId();

		List<Workspace> workspaces = workspaceRepository.findByNameContainingIgnoreCaseAndUserId(name, userId);

		return mapper.entitiesToDto(workspaces);
	}

	@Override
	@Transactional
	public WorkspaceResp addMemberToWorkspace(UUID workspaceId, UUID userId, WorkspaceRole role) {
		if (workspaceId == null) {
			throw new ValidationException("Workspace ID cannot be null");
		}

		if (userId == null) {
			throw new ValidationException("User ID cannot be null");
		}

		if (role == null) {
			throw new ValidationException("Role cannot be null");
		}

		Workspace workspace = workspaceRepository.findById(workspaceId)
				.orElseThrow(() -> new ResourceNotFoundException("Workspace not found with id: " + workspaceId));

		// Validate permissions - only admin or owner can add members
		validator.validateWorkspaceManagementPermissions(workspace);

		// Check if user exists
		if (!userRepository.existsById(userId)) {
			throw new ResourceNotFoundException("User not found with id: " + userId);
		}

		// Check if user is already a member
		if (workspace.getMembers() != null
				&& workspace.getMembers().stream().anyMatch(member -> member.getUserId().equals(userId))) {
			throw new ValidationException("User is already a member of this workspace");
		}

		// Add member to workspace
		workspace.addMember(userId, role);

		Workspace updatedWorkspace = workspaceRepository.save(workspace);
		return mapper.toDto(updatedWorkspace);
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

		Workspace workspace = workspaceRepository.findById(workspaceId)
				.orElseThrow(() -> new ResourceNotFoundException("Workspace not found with id: " + workspaceId));

		// Validate permissions - only admin or owner can remove members
		validator.validateWorkspaceManagementPermissions(workspace);

		// Cannot remove the workspace owner
		if (workspace.getCreatorId().equals(userId)) {
			throw new ValidationException("Cannot remove the workspace owner");
		}

		// Check if user is a member
		boolean isMember = workspace.getMembers() != null
				&& workspace.getMembers().stream().anyMatch(member -> member.getUserId().equals(userId));

		if (!isMember) {
			throw new ValidationException("User is not a member of this workspace");
		}

		// Remove member from workspace
		workspace.removeMember(userId);

		workspaceRepository.save(workspace);
	}

	@Override
	public WorkspaceResp getWorkspaceByOwner(UUID id) {
		// TODO Auto-generated method stub
		return null;
	}
}
