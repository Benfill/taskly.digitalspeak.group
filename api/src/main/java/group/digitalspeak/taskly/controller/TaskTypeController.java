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

import group.digitalspeak.taskly.dto.request.TaskTypeReq;
import group.digitalspeak.taskly.dto.response.TaskTypeResp;
import group.digitalspeak.taskly.service.ITaskTypeService;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/task-types")
@Validated
public class TaskTypeController {
	@Autowired
	private ITaskTypeService service;

	@PostMapping
	public ResponseEntity<TaskTypeResp> createTaskType(@Valid @RequestBody TaskTypeReq taskType) {
		TaskTypeResp createdTaskType = service.createTaskType(taskType);
		return new ResponseEntity<>(createdTaskType, HttpStatus.CREATED);
	}

	@PutMapping("/{id}")
	public ResponseEntity<TaskTypeResp> updateTaskType(@PathVariable UUID id,
			@Valid @RequestBody TaskTypeReq taskType) {
		TaskTypeResp updatedTaskType = service.updateTaskType(id, taskType);
		return ResponseEntity.ok(updatedTaskType);
	}

	@DeleteMapping("/{id}")
	public ResponseEntity<Void> deleteTaskType(@PathVariable UUID id) {
		service.deleteTaskType(id);
		return ResponseEntity.noContent().build();
	}

	@GetMapping("/{id}")
	public ResponseEntity<TaskTypeResp> getTaskTypeById(@PathVariable UUID id) {
		TaskTypeResp taskType = service.getTaskTypeById(id);
		return ResponseEntity.ok(taskType);
	}
}
