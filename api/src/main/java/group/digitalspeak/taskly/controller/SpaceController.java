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

import group.digitalspeak.taskly.dto.request.SpaceReq;
import group.digitalspeak.taskly.dto.request.StatusAssignmentReq;
import group.digitalspeak.taskly.dto.response.GlobalResp;
import group.digitalspeak.taskly.dto.response.SpaceResp;
import group.digitalspeak.taskly.service.ISpaceService;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/spaces")
@Validated
public class SpaceController {
	@Autowired
	private ISpaceService service;

	@PostMapping
	public ResponseEntity<SpaceResp> createSpace(@Valid @RequestBody SpaceReq space) {
		SpaceResp createdSpace = service.createSpace(space);
		return new ResponseEntity<>(createdSpace, HttpStatus.CREATED);
	}

	@PutMapping("/{id}")
	public ResponseEntity<SpaceResp> updateSpace(@PathVariable UUID id, @Valid @RequestBody SpaceReq space) {
		SpaceResp updatedSpace = service.updateSpace(id, space);
		return ResponseEntity.ok(updatedSpace);
	}

	@DeleteMapping("/{id}")
	public ResponseEntity<Void> deleteSpace(@PathVariable UUID id) {
		service.deleteSpace(id);
		return ResponseEntity.noContent().build();
	}

	@GetMapping("/{id}")
	public ResponseEntity<SpaceResp> getSpaceById(@PathVariable UUID id) {
		SpaceResp space = service.getSpaceById(id);
		return ResponseEntity.ok(space);
	}

	@GetMapping("/workspace/{id}")
	public ResponseEntity<List<SpaceResp>> getAllSpaces(@PathVariable UUID id) {
		List<SpaceResp> spaces = service.getAllSpaces(id);
		return ResponseEntity.ok(spaces);
	}

	@GetMapping("/search/space/{id}")
	public ResponseEntity<List<SpaceResp>> searchSpacesByName(@PathVariable UUID id, @RequestParam String name) {
		List<SpaceResp> spaces = service.searchSpacesInWorkspace(id, name);
		return ResponseEntity.ok(spaces);
	}

	@PutMapping("/assign/statuses")
	public ResponseEntity<GlobalResp> assignStatuses(@Valid @RequestBody StatusAssignmentReq req) {
		return ResponseEntity.ok(service.assignStatusToSpace(req));
	}
}
