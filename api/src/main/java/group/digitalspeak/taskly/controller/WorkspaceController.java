package group.digitalspeak.taskly.controller;

import java.util.List;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import group.digitalspeak.taskly.dto.request.WorkspaceReq;
import group.digitalspeak.taskly.dto.response.WorkspaceResp;
import group.digitalspeak.taskly.service.IWorkspaceService;
import jakarta.servlet.ServletRequest;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/workspaces")
public class WorkspaceController {
	@Autowired
	private IWorkspaceService workspaceService;

	@PostMapping
	public ResponseEntity<WorkspaceResp> createWorkspace(@Valid @RequestBody WorkspaceReq workspace,
			ServletRequest req) {
		WorkspaceResp createdWorkspace = workspaceService.createWorkspace(workspace, req);
		return new ResponseEntity<>(createdWorkspace, HttpStatus.CREATED);
	}

	@PutMapping("/{id}")
	public ResponseEntity<WorkspaceResp> updateWorkspace(@PathVariable UUID id,
			@Valid @RequestBody WorkspaceReq workspace, ServletRequest req) {
		WorkspaceResp updatedWorkspace = workspaceService.updateWorkspace(id, workspace, req);
		return ResponseEntity.ok(updatedWorkspace);
	}

	@DeleteMapping("/{id}")
	public ResponseEntity<Void> deleteWorkspace(@PathVariable UUID id, ServletRequest req) {
		workspaceService.deleteWorkspace(id, req);
		return ResponseEntity.noContent().build();
	}

	@GetMapping("/owner/{id}")
	public ResponseEntity<WorkspaceResp> getWorkspaceByOwner(@PathVariable UUID id, ServletRequest req) {
		WorkspaceResp workspace = workspaceService.getWorkspaceByOwner(id, req);
		return ResponseEntity.ok(workspace);
	}

	@GetMapping("/{id}")
	public ResponseEntity<WorkspaceResp> getWorkspaceById(@PathVariable UUID id, ServletRequest req) {
		WorkspaceResp workspace = workspaceService.getWorkspaceById(id, req);
		return ResponseEntity.ok(workspace);
	}

	@GetMapping
	public ResponseEntity<List<WorkspaceResp>> getAllWorkspaces(ServletRequest req) {
		List<WorkspaceResp> workspaces = workspaceService.getAllWorkspaces(req);
		return ResponseEntity.ok(workspaces);
	}

	@GetMapping("/search")
	public ResponseEntity<List<WorkspaceResp>> searchWorkspacesByName(@RequestParam String name, ServletRequest req) {
		List<WorkspaceResp> workspaces = workspaceService.searchWorkspacesByName(name, req);
		return ResponseEntity.ok(workspaces);
	}
}