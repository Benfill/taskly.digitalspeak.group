package group.digitalspeak.taskly.service.impl;

import java.util.List;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.rest.webmvc.ResourceNotFoundException;

import group.digitalspeak.taskly.dto.request.SpaceReq;
import group.digitalspeak.taskly.dto.response.SpaceResp;
import group.digitalspeak.taskly.mapper.SpaceMapper;
import group.digitalspeak.taskly.model.entity.Space;
import group.digitalspeak.taskly.repository.SpaceRepository;
import group.digitalspeak.taskly.service.ISpaceService;

public class SpaceService implements ISpaceService {

	@Autowired
	private SpaceRepository repository;
	@Autowired
	private SpaceMapper mapper;

	@Override
	public SpaceResp createSpace(SpaceReq dto) {
		Space space = mapper.dtoToEntity(dto);
		return mapper.entityToDto(repository.save(space));

	}

	@Override
	public SpaceResp updateSpace(UUID id, SpaceReq dto) {
		Space space = repository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Space not found"));
		/* space */
		return null;
	}

	@Override
	public void deleteSpace(UUID id) {
		// TODO Auto-generated method stub

	}

	@Override
	public SpaceResp getSpaceById(UUID id) {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public List<SpaceResp> getAllSpaces(UUID workspaceId) {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public List<SpaceResp> getAllSpacesByWorkspace(UUID workspaceId) {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public List<SpaceResp> searchSpacesInWorkspace(UUID workspaceId, String name) {
		// TODO Auto-generated method stub
		return null;
	}

}
