package group.digitalspeak.taskly.service;

import java.util.List;
import java.util.UUID;

import group.digitalspeak.taskly.dto.request.FolderReq;
import group.digitalspeak.taskly.dto.response.FolderResp;

public interface IFolderService {
	FolderResp createFolder(FolderReq Folder);

	FolderResp updateFolder(UUID id, FolderReq Folder);

	void deleteFolder(UUID id);

	FolderResp getFolderById(UUID id);

	List<FolderResp> getAllFoldersBySpace(UUID spaceId);

	List<FolderResp> getAllFoldersBySpaceAndName(UUID spaceId, String name);
}
