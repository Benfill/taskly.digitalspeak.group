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

import group.digitalspeak.taskly.dto.request.TagReq;
import group.digitalspeak.taskly.dto.response.TagResp;
import group.digitalspeak.taskly.service.ITagService;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/spaces")
@Validated
public class TagController {
	@Autowired
	private ITagService service;

	@PostMapping
	public ResponseEntity<TagResp> createTag(@Valid @RequestBody TagReq space) {
		TagResp createdTag = service.createTag(space);
		return new ResponseEntity<>(createdTag, HttpStatus.CREATED);
	}

	@PutMapping("/{id}")
	public ResponseEntity<TagResp> updateTag(@PathVariable UUID id, @Valid @RequestBody TagReq space) {
		TagResp updatedTag = service.updateTag(id, space);
		return ResponseEntity.ok(updatedTag);
	}

	@DeleteMapping("/{id}")
	public ResponseEntity<Void> deleteTag(@PathVariable UUID id) {
		service.deleteTag(id);
		return ResponseEntity.noContent().build();
	}

	@GetMapping("/space/{id}")
	public ResponseEntity<TagResp> getTagById(@PathVariable UUID spaceId) {
		TagResp tag = service.getTagById(spaceId);
		return ResponseEntity.ok(tag);
	}

	@GetMapping("/space/{id}")
	public ResponseEntity<List<TagResp>> getTasksBySpace(@PathVariable UUID spaceId) {
		List<TagResp> tags = service.getBySpaceId(spaceId);
		return ResponseEntity.ok(tags);
	}

	@GetMapping("/workspace/{id}")
	public ResponseEntity<List<TagResp>> getBySpaceAndName(@PathVariable UUID spaceId, @PathVariable String name) {
		List<TagResp> tags = service.getBySpaceIdAndNameContainingIgnoreCase(spaceId, name);
		return ResponseEntity.ok(tags);
	}

	@GetMapping("/details/{id}")
	public ResponseEntity<TagResp> getagsById(@PathVariable UUID id) {
		TagResp tag = service.getTagById(id);
		return ResponseEntity.ok(tag);
	}
}
