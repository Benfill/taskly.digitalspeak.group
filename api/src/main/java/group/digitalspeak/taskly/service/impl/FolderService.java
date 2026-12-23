package group.digitalspeak.taskly.service.impl;

import jakarta.validation.ValidationException;
import group.digitalspeak.taskly.vallidation.WorkspaceValidation;
import java.util.List;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import group.digitalspeak.taskly.exception.ResourceNotFoundException;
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

	@Autowired
	private WorkspaceValidation validator;

	@Override
	public Folder getFolderById(UUID id) {
		return repository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Folder not found"));
	}

	@Override
	public FolderResp createFolder(FolderReq folder) {
		Space space = spaceService.getById(folder.getSpaceId());

		validator.requireContributor(space.getWorkspace().getId());
		Folder newFolder = mapper.dtoToEntity(folder);

		if (folder.getParentId() != null) {
			Folder parent = getFolderById(folder.getParentId());
			if (!parent.getSpace().getId().equals(space.getId())) {
				throw new ValidationException("The parent folder must be in the same space");
			}
			newFolder.setParent(parent);
		}

		newFolder.setSpace(space);
		return mapper.entityToDto(repository.save(newFolder));
	}

	@Override
	public FolderResp updateFolder(UUID id, FolderReq dto) {
		Folder exisitentFolder = getFolderById(id);
		validator.requireContributor(exisitentFolder.getSpace().getWorkspace().getId());
		return null;
	}

	@Override
	public void deleteFolder(UUID id) {
		Folder exisitentFolder = getFolderById(id);
		validator.requireContributor(exisitentFolder.getSpace().getWorkspace().getId());
		repository.delete(exisitentFolder);
	}

	@Override
	public FolderResp getFolder(UUID id) {
		Folder folder = getFolderById(id);
		validator.requireMember(folder.getSpace().getWorkspace().getId());
		return mapper.entityToDto(folder);
	}

	@Override
	public List<FolderResp> getAllFoldersBySpace(UUID spaceId) {
		validator.requireMember(spaceService.getById(spaceId).getWorkspace().getId());
		return mapper.entitiesToDto(repository.findBySpaceId(spaceId));
	}

	@Override
	public List<FolderResp> getAllFoldersBySpaceAndName(UUID spaceId, String name) {
		validator.requireMember(spaceService.getById(spaceId).getWorkspace().getId());
		return mapper.entitiesToDto(repository.findBySpaceIdAndNameContainingIgnoreCase(spaceId, name));
	}

}
