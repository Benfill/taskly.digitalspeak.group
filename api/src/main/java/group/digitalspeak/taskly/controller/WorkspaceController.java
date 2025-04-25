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
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import group.digitalspeak.taskly.dto.response.WorkspaceResp;
import group.digitalspeak.taskly.model.entity.Workspace;
import group.digitalspeak.taskly.model.entity.enums.WorkspaceRole;
import group.digitalspeak.taskly.service.IWorkspaceService;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/workspaces")
@Validated
public class WorkspaceController {

	private final IWorkspaceService workspaceService;

	@Autowired
	public WorkspaceController(IWorkspaceService workspaceService) {
		this.workspaceService = workspaceService;
	}

	@PostMapping
	public ResponseEntity<WorkspaceResp> createWorkspace(@Valid @RequestBody Workspace workspace) {
		WorkspaceResp createdWorkspace = workspaceService.createWorkspace(workspace);
		return new ResponseEntity<>(createdWorkspace, HttpStatus.CREATED);
	}

	@PutMapping("/{id}")
	public ResponseEntity<WorkspaceResp> updateWorkspace(@PathVariable UUID id,
			@Valid @RequestBody Workspace workspace) {
		WorkspaceResp updatedWorkspace = workspaceService.updateWorkspace(id, workspace);
		return ResponseEntity.ok(updatedWorkspace);
	}

	@DeleteMapping("/{id}")
	public ResponseEntity<Void> deleteWorkspace(@PathVariable UUID id) {
		workspaceService.deleteWorkspace(id);
		return ResponseEntity.noContent().build();
	}

	@GetMapping("/owner/{id}")
	public ResponseEntity<WorkspaceResp> getWorkspaceByOwner(@PathVariable UUID id) {
		WorkspaceResp workspace = workspaceService.getWorkspaceByOwner(id);
		return ResponseEntity.ok(workspace);
	}

	@GetMapping("/{id}")
	public ResponseEntity<WorkspaceResp> getWorkspaceById(@PathVariable UUID id) {
		WorkspaceResp workspace = workspaceService.getWorkspaceById(id);
		return ResponseEntity.ok(workspace);
	}

	@GetMapping
	public ResponseEntity<List<WorkspaceResp>> getAllWorkspaces() {
		List<WorkspaceResp> workspaces = workspaceService.getAllWorkspaces();
		return ResponseEntity.ok(workspaces);
	}

	@GetMapping("/search")
	public ResponseEntity<List<WorkspaceResp>> searchWorkspacesByName(@RequestParam String name) {
		List<WorkspaceResp> workspaces = workspaceService.searchWorkspacesByName(name);
		return ResponseEntity.ok(workspaces);
	}

	@PostMapping("/{workspaceId}/members/{userId}")
	public ResponseEntity<WorkspaceResp> addMemberToWorkspace(@PathVariable UUID workspaceId, @PathVariable UUID userId,
			@RequestParam WorkspaceRole role) {
		WorkspaceResp workspace = workspaceService.addMemberToWorkspace(workspaceId, userId, role);
		return ResponseEntity.ok(workspace);
	}

	@DeleteMapping("/{workspaceId}/members/{userId}")
	public ResponseEntity<Void> removeMemberFromWorkspace(@PathVariable UUID workspaceId, @PathVariable UUID userId) {
		workspaceService.removeMemberFromWorkspace(workspaceId, userId);
		return ResponseEntity.noContent().build();
	}
}