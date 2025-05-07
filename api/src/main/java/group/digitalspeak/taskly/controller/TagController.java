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

import group.digitalspeak.taskly.dto.request.TagReq;
import group.digitalspeak.taskly.dto.response.TagResp;
import group.digitalspeak.taskly.service.ITagService;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/tags")
@Validated
public class TagController {
	@Autowired
	private ITagService service;

	@PostMapping
	public ResponseEntity<TagResp> createTag(@Valid @RequestBody TagReq tag) {
		TagResp createdTag = service.createTag(tag);
		return new ResponseEntity<>(createdTag, HttpStatus.CREATED);
	}

	@PutMapping("/{id}")
	public ResponseEntity<TagResp> updateTag(@PathVariable UUID id, @Valid @RequestBody TagReq tag) {
		TagResp updatedTag = service.updateTag(id, tag);
		return ResponseEntity.ok(updatedTag);
	}

	@DeleteMapping("/{id}")
	public ResponseEntity<Void> deleteTag(@PathVariable UUID id) {
		service.deleteTag(id);
		return ResponseEntity.noContent().build();
	}

	@GetMapping("/{id}")
	public ResponseEntity<TagResp> getTagById(@PathVariable UUID id) {
		TagResp tag = service.getTagById(id);
		return ResponseEntity.ok(tag);
	}

	@GetMapping("/space/{spaceId}")
	public ResponseEntity<List<TagResp>> getTagsBySpace(@PathVariable UUID spaceId) {
		List<TagResp> tags = service.getBySpaceId(spaceId);
		return ResponseEntity.ok(tags);
	}

	@GetMapping("/search")
	public ResponseEntity<List<TagResp>> getBySpaceAndName(@RequestParam UUID spaceId, @RequestParam String name) {
		List<TagResp> tags = service.getBySpaceIdAndNameContainingIgnoreCase(spaceId, name);
		return ResponseEntity.ok(tags);
	}
}