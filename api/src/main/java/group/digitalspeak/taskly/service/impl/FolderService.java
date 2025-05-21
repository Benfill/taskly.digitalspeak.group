package group.digitalspeak.taskly.service.impl;

import java.util.List;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.rest.webmvc.ResourceNotFoundException;
import org.springframework.stereotype.Service;

import group.digitalspeak.taskly.dto.request.FolderReq;
import group.digitalspeak.taskly.dto.response.FolderResp;
import group.digitalspeak.taskly.mapper.FolderMapper;
import group.digitalspeak.taskly.model.entity.Folder;
import group.digitalspeak.taskly.model.entity.Space;
import group.digitalspeak.taskly.repository.FolderRepository;
import group.digitalspeak.taskly.service.IFolderService;
import group.digitalspeak.taskly.service.ISpaceService;

@Service
public class FolderService implements IFolderService {

	@Autowired
	private FolderRepository repository;

	@Autowired
	private FolderMapper mapper;

	@Autowired
	private ISpaceService spaceService;

	@Override
	public Folder getFolderById(UUID id) {
		return repository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Folder not found"));
	}

	@Override
	public FolderResp createFolder(FolderReq folder) {
		Space space = spaceService.getById(folder.getSpaceId());

		Folder newFolder = mapper.dtoToEntity(folder);

		if (folder.getParentId() != null) {
			Folder parent = getFolderById(folder.getParentId());
			newFolder.setParent(parent);
		}

		newFolder.setSpace(space);
		return mapper.entityToDto(repository.save(newFolder));
	}

	@Override
	public FolderResp updateFolder(UUID id, FolderReq dto) {
		Folder exisitentFolder = getFolderById(id);
		return null;
	}

	@Override
	public void deleteFolder(UUID id) {
		Folder exisitentFolder = getFolderById(id);
		repository.delete(exisitentFolder);
	}

	@Override
	public FolderResp getFolder(UUID id) {
		return mapper.entityToDto(getFolderById(id));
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
