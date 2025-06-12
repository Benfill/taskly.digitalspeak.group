package group.digitalspeak.taskly.service.impl;

import java.util.List;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.rest.webmvc.ResourceNotFoundException;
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

	@Override
	public Space getById(UUID id) {
		return repository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Space not found"));
	}

	@Override
	public SpaceResp createSpace(SpaceReq dto) {
		Workspace workspace = workspaceService.getWorkspaceById(dto.getWorkspaceId());
		Space space = mapper.dtoToEntity(dto);
		space.setWorkspace(workspace);
		return mapper.entityToDto(repository.save(space));

	}

	@Override
	public SpaceResp updateSpace(UUID id, SpaceReq dto) {
		Space existingSpace = getById(id);

		// Create a new entity from DTO
		Space updatedData = mapper.dtoToEntity(dto);

		if (existingSpace.getWorkspace().getId() != dto.getWorkspaceId()) {
			Workspace workspace = workspaceService.getWorkspaceById(dto.getWorkspaceId());
			updatedData.setWorkspace(workspace);
		}

		// Keep the same ID
		updatedData.setId(existingSpace.getId());

		// Save the updated workspace
		Space updatedWorkspace = repository.save(updatedData);
		return mapper.entityToDto(updatedWorkspace);
	}

	@Override
	public void deleteSpace(UUID id) {
		Space existingSpace = getById(id);

		repository.delete(existingSpace);

	}

	@Override
	public SpaceResp getSpaceById(UUID id) {
		return mapper.entityToDto(getById(id));
	}

	@Override
	public List<SpaceResp> getAllSpaces(UUID workspaceId) {
		return mapper.entitiesToDto(repository.findByWorkspaceId(workspaceId));
	}

	@Override
	public List<SpaceResp> getAllSpacesByWorkspace(UUID workspaceId) {
		List<Space> spaces = repository.findByWorkspaceId(workspaceId);
		return mapper.entitiesToDto(spaces);
	}

	@Override
	public List<SpaceResp> searchSpacesInWorkspace(UUID workspaceId, String name) {
		List<Space> spaces = repository.findByWorkspaceIdAndName(workspaceId, name);
		return mapper.entitiesToDto(spaces);
	}

	@Override
	public GlobalResp assignStatusToSpace(StatusAssignmentReq req) {
		Space space = getById(req.getSpaceId());

		List<Status> statuses = statusRepository.findAllById(req.getStatusIds());
		space.setStatuses(statuses);

		repository.save(space);

		return GlobalResp.builder().message("Task statuses assigned successfully").build();
	}

}
