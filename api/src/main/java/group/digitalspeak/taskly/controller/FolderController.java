package group.digitalspeak.taskly.controller;

import java.util.List;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import group.digitalspeak.taskly.dto.request.FolderReq;
import group.digitalspeak.taskly.dto.response.FolderResp;
import group.digitalspeak.taskly.service.IFolderService;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/folders")
@Validated
public class FolderController {
	@Autowired
	private IFolderService service;

	@PostMapping
	public ResponseEntity<FolderResp> createFolder(@Valid @RequestBody FolderReq Folder) {
		FolderResp createdFolder = service.createFolder(Folder);
		return new ResponseEntity<>(createdFolder, HttpStatus.CREATED);
	}

	@PutMapping("/{id}")
	public ResponseEntity<FolderResp> updateFolder(@PathVariable UUID id, @Valid @RequestBody FolderReq Folder) {
		FolderResp updatedFolder = service.updateFolder(id, Folder);
		return ResponseEntity.ok(updatedFolder);
	}

	@DeleteMapping("/{id}")
	public ResponseEntity<Void> deleteFolder(@PathVariable UUID id) {
		service.deleteFolder(id);
		return ResponseEntity.noContent().build();
	}

	@GetMapping("/{id}")
	public ResponseEntity<FolderResp> getFolderById(@PathVariable UUID id) {
		FolderResp Folder = service.getFolderById(id);
		return ResponseEntity.ok(Folder);
	}

	@GetMapping("/Folder/{id}")
	public ResponseEntity<List<FolderResp>> getAllFoldersBySpace(@PathVariable UUID id) {
		List<FolderResp> Folders = service.getAllFoldersBySpace(id);
		return ResponseEntity.ok(Folders);
	}

	@GetMapping("/space/{id}/{name}")
	public ResponseEntity<List<FolderResp>> searchFoldersBySpaceAndName(@PathVariable UUID id,
			@PathVariable String name) {
		List<FolderResp> Folders = service.getAllFoldersBySpaceAndName(id, name);
		return ResponseEntity.ok(Folders);
	}
}
