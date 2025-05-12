package group.digitalspeak.taskly.service.impl;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.rest.webmvc.ResourceNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import group.digitalspeak.taskly.dto.request.WorkspaceReq;
import group.digitalspeak.taskly.dto.response.WorkspaceResp;
import group.digitalspeak.taskly.mapper.WorkspaceMapper;
import group.digitalspeak.taskly.model.entity.Workspace;
import group.digitalspeak.taskly.model.entity.WorkspaceMember;
import group.digitalspeak.taskly.model.entity.enums.WorkspaceRole;
import group.digitalspeak.taskly.repository.UserRepository;
import group.digitalspeak.taskly.repository.WorkspaceMemberRepository;
import group.digitalspeak.taskly.repository.WorkspaceRepository;
import group.digitalspeak.taskly.service.IAuthClientService;
import group.digitalspeak.taskly.service.IWorkspaceMemberService;
import group.digitalspeak.taskly.service.IWorkspaceService;
import group.digitalspeak.taskly.vallidation.WorkspaceValidation;
import jakarta.servlet.ServletRequest;
import jakarta.validation.ValidationException;

@Service
public class WorkspaceService implements IWorkspaceService {
	@Autowired
	private WorkspaceRepository workspaceRepository;
	@Autowired
	private UserRepository userRepository;
	@Autowired
	private WorkspaceMemberRepository memberRepository;
	@Autowired
	private WorkspaceValidation validator;
	@Autowired
	private WorkspaceMapper mapper;
	@Autowired
	private IAuthClientService authService;
	@Autowired
	private IWorkspaceMemberService memberService;

	@Override
	@Transactional
	public WorkspaceResp createWorkspace(WorkspaceReq workspaceReq, ServletRequest servletRequest) {
		validator.validateWorkspace(workspaceReq);

		UUID ownerId = authService.getCurrentUserId(servletRequest);

		// Convert DTO to entity
		Workspace workspace = mapper.dtoToEntity(workspaceReq);
		workspace.setCreatorId(ownerId);

		// Save workspace first
		Workspace savedWorkspace = workspaceRepository.save(workspace);

		// Add owner as member
		WorkspaceMember member = memberService.addMemberToWorkspace(savedWorkspace.getId(), ownerId,
				WorkspaceRole.OWNER);

		// Return workspace with members
		return mapper.entityToDto(savedWorkspace);
	}

	@Override
	@Transactional
	public WorkspaceResp updateWorkspace(UUID id, WorkspaceReq workspaceReq, ServletRequest servletRequest) {
		if (id == null) {
			throw new ValidationException("Workspace ID cannot be null");
		}

		Workspace existingWorkspace = workspaceRepository.findById(id)
				.orElseThrow(() -> new ResourceNotFoundException("Workspace not found with id: " + id));

		// Validate permissions
		validator.validateWorkspacePermissions(existingWorkspace, servletRequest);

		// Validate workspace data
		validator.validateWorkspace(workspaceReq);

		// Create a new entity from DTO
		Workspace updatedData = mapper.dtoToEntity(workspaceReq);

		// Keep the same ID and creator
		updatedData.setId(existingWorkspace.getId());
		updatedData.setCreatorId(existingWorkspace.getCreatorId());

		// Save the updated workspace
		Workspace updatedWorkspace = workspaceRepository.save(updatedData);
		return mapper.entityToDto(updatedWorkspace);
	}

	@Override
	@Transactional
	public void deleteWorkspace(UUID id, ServletRequest servletRequest) {
		if (id == null) {
			throw new ValidationException("Workspace ID cannot be null");
		}

		Workspace workspace = workspaceRepository.findById(id)
				.orElseThrow(() -> new ResourceNotFoundException("Workspace not found with id: " + id));

		// Validate permissions - only owner can delete
		validator.validateWorkspaceOwnership(workspace, servletRequest);

		workspaceRepository.delete(workspace);
	}

	@Override
	public WorkspaceResp getWorkspaceById(UUID id, ServletRequest servletRequest) {
		if (id == null) {
			throw new ValidationException("Workspace ID cannot be null");
		}

		Workspace workspace = workspaceRepository.findById(id)
				.orElseThrow(() -> new ResourceNotFoundException("Workspace not found with id: " + id));

		// Check if user has access to this workspace
		validator.validateWorkspaceAccess(workspace, servletRequest);

		return mapper.entityToDto(workspace);
	}

	@Override
	public List<WorkspaceResp> getAllWorkspaces(ServletRequest servletRequest) {
		UUID userId = authService.getCurrentUserId(servletRequest);

		// Get all workspaces where the user is a member
		List<Workspace> workspaces = workspaceRepository.findByMember(userId);

		return mapper.entitiesToDto(workspaces);
	}

	@Override
	public List<WorkspaceResp> searchWorkspacesByName(String name, ServletRequest servletRequest) {
		if (name == null || name.trim().isEmpty()) {
			throw new ValidationException("Search name cannot be empty");
		}

		UUID userId = authService.getCurrentUserId(servletRequest);

		// Find workspaces by name
		List<Workspace> workspaces = workspaceRepository.findByNameContainingIgnoreCase(name);

		// Filter for user access - users should only see workspaces they're members of
		List<Workspace> filteredWorkspaces = workspaces.stream().filter(workspace -> {
			// Check if user is creator
			if (workspace.getCreatorId().equals(userId)) {
				return true;
			}

			// Check if user is a member
			return memberRepository.findByWorkspaceIdAndUserId(workspace.getId(), userId).isPresent();
		}).collect(Collectors.toList());

		return mapper.entitiesToDto(filteredWorkspaces);
	}

	@Override
	@Transactional
	public WorkspaceResp addMemberToWorkspace(UUID workspaceId, UUID userId, WorkspaceRole role,
			ServletRequest servletRequest) {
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
		validator.validateWorkspaceManagementPermissions(workspace, servletRequest);

		// Check if user exists
		if (!userRepository.existsById(userId)) {
			throw new ResourceNotFoundException("User not found with id: " + userId);
		}

		// Check if user is already a member
		if (memberRepository.findByWorkspaceIdAndUserId(workspaceId, userId).isPresent()) {
			throw new ValidationException("User is already a member of this workspace");
		}

		// Add member to workspace through the member service
		memberService.addMemberToWorkspace(workspaceId, userId, role);

		// Get updated workspace
		Workspace updatedWorkspace = workspaceRepository.findById(workspaceId).get();
		return mapper.entityToDto(updatedWorkspace);
	}

	@Override
	@Transactional
	public void removeMemberFromWorkspace(UUID workspaceId, UUID userId, ServletRequest servletRequest) {
		if (workspaceId == null) {
			throw new ValidationException("Workspace ID cannot be null");
		}

		if (userId == null) {
			throw new ValidationException("User ID cannot be null");
		}

		Workspace workspace = workspaceRepository.findById(workspaceId)
				.orElseThrow(() -> new ResourceNotFoundException("Workspace not found with id: " + workspaceId));

		// Validate permissions - only admin or owner can remove members
		validator.validateWorkspaceManagementPermissions(workspace, servletRequest);

		// Cannot remove the workspace owner
		if (workspace.getCreatorId().equals(userId)) {
			throw new ValidationException("Cannot remove the workspace owner");
		}

		// Use member service to remove the member
		memberService.removeMemberFromWorkspace(workspaceId, userId);
	}

	@Override
	public WorkspaceResp getWorkspaceByOwner(UUID ownerId, ServletRequest servletRequest) {
		if (ownerId == null) {
			throw new ValidationException("Owner ID cannot be null");
		}

		Workspace workspace = workspaceRepository.findByCreatorId(ownerId)
				.orElseThrow(() -> new ResourceNotFoundException("Workspace not found for owner with id: " + ownerId));

		// Check if the current user has access
		validator.validateWorkspaceAccess(workspace, servletRequest);

		return mapper.entityToDto(workspace);
	}
}
