package group.digitalspeak.taskly.service.impl;

import org.springframework.security.access.AccessDeniedException;
import group.digitalspeak.taskly.vallidation.WorkspaceValidation;
import java.util.List;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import group.digitalspeak.taskly.exception.ResourceNotFoundException;
import org.springframework.stereotype.Service;

import group.digitalspeak.taskly.dto.request.SpaceReq;
import group.digitalspeak.taskly.dto.request.StatusAssignmentReq;
import group.digitalspeak.taskly.dto.response.GlobalResp;
import group.digitalspeak.taskly.dto.response.SpaceResp;
import group.digitalspeak.taskly.mapper.SpaceMapper;
import group.digitalspeak.taskly.model.entity.Space;
import group.digitalspeak.taskly.model.entity.Status;
import group.digitalspeak.taskly.model.entity.Workspace;
import group.digitalspeak.taskly.repository.SpaceRepository;
import group.digitalspeak.taskly.repository.StatusRepository;
import group.digitalspeak.taskly.service.ISpaceService;
import group.digitalspeak.taskly.service.IWorkspaceService;

@Service
public class SpaceService implements ISpaceService {

	@Autowired
	private SpaceRepository repository;
	@Autowired
	private SpaceMapper mapper;
	@Autowired
	private IWorkspaceService workspaceService;
	@Autowired
	private StatusRepository statusRepository;

	@Autowired
	private WorkspaceValidation validator;

	@Override
	public Space getById(UUID id) {
		return repository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Space not found"));
	}

	@Override
	public SpaceResp createSpace(SpaceReq dto) {
		validator.requireManager(dto.getWorkspaceId());
		Workspace workspace = workspaceService.getWorkspaceById(dto.getWorkspaceId());
		Space space = mapper.dtoToEntity(dto);
		space.setWorkspace(workspace);
		return mapper.entityToDto(repository.save(space));

	}

	@Override
	public SpaceResp updateSpace(UUID id, SpaceReq dto) {
		Space existingSpace = getById(id);

		validator.requireManager(existingSpace.getWorkspace().getId());

		if (!existingSpace.getWorkspace().getId().equals(dto.getWorkspaceId())) {
			validator.requireManager(dto.getWorkspaceId());
			existingSpace.setWorkspace(workspaceService.getWorkspaceById(dto.getWorkspaceId()));
		}

		mapper.updateEntity(dto, existingSpace);

		// Save the updated workspace
		Space updatedWorkspace = repository.save(existingSpace);
		return mapper.entityToDto(updatedWorkspace);
	}

	@Override
	public void deleteSpace(UUID id) {
		Space existingSpace = getById(id);

		validator.requireManager(existingSpace.getWorkspace().getId());
		repository.delete(existingSpace);

	}

	@Override
	public SpaceResp getSpaceById(UUID id) {
		Space space = getById(id);
		validator.requireMember(space.getWorkspace().getId());
		return mapper.entityToDto(space);
	}

	@Override
	public List<SpaceResp> getAllSpaces(UUID workspaceId) {
		return getAllSpacesByWorkspace(workspaceId);
	}

	@Override
	public List<SpaceResp> getAllSpacesByWorkspace(UUID workspaceId) {
		validator.requireMember(workspaceId);
		List<Space> spaces = repository.findByWorkspaceId(workspaceId);
		return mapper.entitiesToDto(spaces);
	}

	@Override
	public List<SpaceResp> searchSpacesInWorkspace(UUID workspaceId, String name) {
		validator.requireMember(workspaceId);
		List<Space> spaces = repository.findByWorkspaceIdAndName(workspaceId, name);
		return mapper.entitiesToDto(spaces);
	}

	@Override
	public GlobalResp assignStatusToSpace(StatusAssignmentReq req) {
		Space space = getById(req.getSpaceId());

		UUID workspaceId = space.getWorkspace().getId();
		validator.requireManager(workspaceId);

		List<Status> statuses = statusRepository.findAllById(req.getStatusIds());
		for (Status status : statuses) {
			if (status.getSpace() == null || !workspaceId.equals(status.getSpace().getWorkspace().getId())) {
				throw new AccessDeniedException("The status belongs to another workspace");
			}
			status.setSpace(space);
		}
		statusRepository.saveAll(statuses);

		return GlobalResp.builder().message("Task statuses assigned successfully").build();
	}

}
