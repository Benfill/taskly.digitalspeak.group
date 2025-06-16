package group.digitalspeak.taskly.controller;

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

import group.digitalspeak.taskly.dto.request.OrderedStatusReq;
import group.digitalspeak.taskly.dto.request.StatusReq;
import group.digitalspeak.taskly.dto.response.StatusResp;
import group.digitalspeak.taskly.service.IStatusService;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/statuses")
@Validated
public class StatusController {
	@Autowired
	private IStatusService service;

	@PostMapping
	public ResponseEntity<StatusResp> createStatus(@Valid @RequestBody StatusReq status) {
		StatusResp createdStatus = service.createStatus(status);
		return new ResponseEntity<>(createdStatus, HttpStatus.CREATED);
	}

	@PutMapping("/{id}")
	public ResponseEntity<StatusResp> updateStatus(@PathVariable UUID id, @Valid @RequestBody StatusReq status) {
		StatusResp updatedStatus = service.updateStatus(id, status);
		return ResponseEntity.ok(updatedStatus);
	}

	@DeleteMapping("/{id}")
	public ResponseEntity<Void> deleteStatus(@PathVariable UUID id) {
		service.deleteStatus(id);
		return ResponseEntity.noContent().build();
	}

	@GetMapping("/{id}")
	public ResponseEntity<StatusResp> getStatusById(@PathVariable UUID id) {
		StatusResp status = service.getStatusById(id);
		return ResponseEntity.ok(status);
	}

	public ResponseEntity<?> getAllStatusesBySpace(@PathVariable UUID spaceId) {
		return ResponseEntity.ok(service.getAllStatusesBySpace(spaceId));

	}

	public ResponseEntity<?> getStatusesByType(@PathVariable UUID typeId) {
		return ResponseEntity.ok(service.getStatusesByType(typeId));
	}

	public ResponseEntity<?> getAllStatusesBySpaceAndType(@PathVariable UUID spaceId, @PathVariable UUID typeId) {
		return ResponseEntity.ok(service.getAllStatusesBySpaceAndType(spaceId, typeId));

	}

	public ResponseEntity<?> reorderStatuses(@PathVariable UUID spaceId,
			@Valid @RequestBody OrderedStatusReq orderedStatusReq) {
		service.reorderStatuses(spaceId, orderedStatusReq);
		return ResponseEntity.noContent().build();
	}

	public ResponseEntity<?> getBySpaceIdOrderByOrderIndexAsc(@PathVariable UUID spaceId) {
		return ResponseEntity.ok(service.getBySpaceIdOrderByOrderIndexAsc(spaceId));

	}
}
