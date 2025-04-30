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

import group.digitalspeak.taskly.dto.request.TaskReq;
import group.digitalspeak.taskly.dto.response.TaskResp;
import group.digitalspeak.taskly.service.ITaskService;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/Tasks")
@Validated
public class TaskController {
	@Autowired
	private ITaskService service;

	@PostMapping
	public ResponseEntity<TaskResp> createTask(@Valid @RequestBody TaskReq Task) {
		TaskResp createdTask = service.createTask(Task);
		return new ResponseEntity<>(createdTask, HttpStatus.CREATED);
	}

	@PutMapping("/{id}")
	public ResponseEntity<TaskResp> updateTask(@PathVariable UUID id, @Valid @RequestBody TaskReq Task) {
		TaskResp updatedTask = service.updateTask(id, Task);
		return ResponseEntity.ok(updatedTask);
	}

	@DeleteMapping("/{id}")
	public ResponseEntity<Void> deleteTask(@PathVariable UUID id) {
		service.deleteTask(id);
		return ResponseEntity.noContent().build();
	}

	@GetMapping("/{id}")
	public ResponseEntity<TaskResp> getTaskById(@PathVariable UUID id) {
		TaskResp Task = service.getTaskById(id);
		return ResponseEntity.ok(Task);
	}

	@GetMapping("/Task/{id}")
	public ResponseEntity<List<TaskResp>> getAllTasksBySpace(@PathVariable UUID id) {
		List<TaskResp> Tasks = service.getAllTasksBySpace(id);
		return ResponseEntity.ok(Tasks);
	}

	@GetMapping("/space/{id}/{name}")
	public ResponseEntity<List<TaskResp>> searchTasksBySpaceAndName(@PathVariable UUID id, @PathVariable String name) {
		List<TaskResp> Tasks = service.getAllTasksBySpaceAndName(id, name);
		return ResponseEntity.ok(Tasks);
	}
}
