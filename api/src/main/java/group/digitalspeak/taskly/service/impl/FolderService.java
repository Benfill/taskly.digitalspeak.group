package group.digitalspeak.taskly.service.impl;

import java.util.List;
import java.util.UUID;

import org.springframework.data.rest.webmvc.ResourceNotFoundException;
import org.springframework.stereotype.Service;

import group.digitalspeak.taskly.dto.request.FolderReq;
import group.digitalspeak.taskly.dto.response.FolderResp;
import group.digitalspeak.taskly.mapper.FolderMapper;
import group.digitalspeak.taskly.model.entity.Folder;
import group.digitalspeak.taskly.repository.FolderRepository;
import group.digitalspeak.taskly.service.IFolderService;

@Service
public class FolderService implements IFolderService {

	private FolderRepository repository;
	private FolderMapper mapper;

	private Folder getById(UUID id) {
		return repository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Folder not found"));
	}

	@Override
	public FolderResp createFolder(FolderReq Folder) {
		Folder newFolder = mapper.dtoToEntity(Folder);
		return mapper.entityToDto(repository.save(newFolder));
	}

	@Override
	public FolderResp updateFolder(UUID id, FolderReq dto) {
		Folder exisitentFolder = getById(id);
		return null;
	}

	@Override
	public void deleteFolder(UUID id) {
		Folder exisitentFolder = getById(id);
		repository.delete(exisitentFolder);
	}

	@Override
	public FolderResp getFolderById(UUID id) {
		return mapper.entityToDto(getById(id));
	}

	@Override
	public List<FolderResp> getAllFoldersBySpace(UUID spaceId) {
		return mapper.entitiesToDto(repository.findBySpaceId(spaceId));
	}

	@Override
	public List<FolderResp> getAllFoldersBySpaceAndName(UUID spaceId, String name) {
		return mapper.entitiesToDto(repository.findBySpaceIdAndNameContainingIgnoreCase(spaceId, name));
	}

}
