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

import group.digitalspeak.taskly.dto.request.TaskDateDto;
import group.digitalspeak.taskly.dto.request.TaskReq;
import group.digitalspeak.taskly.dto.request.TypeAssignmentReq;
import group.digitalspeak.taskly.dto.response.GlobalResp;
import group.digitalspeak.taskly.dto.response.TaskResp;
import group.digitalspeak.taskly.model.entity.Status;
import group.digitalspeak.taskly.service.ITaskService;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/tasks")
@Validated
public class TaskController {
	@Autowired
	private ITaskService service;

	@PostMapping
	public ResponseEntity<TaskResp> createTask(@Valid @RequestBody TaskReq task) {
		TaskResp createdTask = service.createTask(task);
		return new ResponseEntity<>(createdTask, HttpStatus.CREATED);
	}

	@PutMapping("/{id}")
	public ResponseEntity<TaskResp> updateTask(@PathVariable UUID id, @Valid @RequestBody Status status) {
		TaskResp updatedTask = service.changeTaskStatus(id, status);
		return ResponseEntity.ok(updatedTask);
	}

	@PutMapping("/status/{id}")
	public ResponseEntity<TaskResp> updateTaskStatus(@PathVariable UUID id, @Valid @RequestBody TaskReq task) {
		TaskResp updatedTask = service.updateTask(id, task);
		return ResponseEntity.ok(updatedTask);
	}

	@PutMapping("/assign/{id}/{userId}")
	public ResponseEntity<TaskResp> assignTaskToUser(@PathVariable UUID id, @PathVariable UUID userId) {
		TaskResp updatedTask = service.assignTaskToUser(id, userId);
		return ResponseEntity.ok(updatedTask);
	}

	@PutMapping("/unassign/{id}/{userId}")
	public ResponseEntity<TaskResp> unassignTaskFromUser(@PathVariable UUID id, @PathVariable UUID userId) {
		TaskResp updatedTask = service.unassignTaskFromUser(id, userId);
		return ResponseEntity.ok(updatedTask);
	}

	@PutMapping("/tag/{id}/{tagId}")
	public ResponseEntity<TaskResp> addTagToTask(@PathVariable UUID id, @PathVariable UUID tagId) {
		TaskResp updatedTask = service.addTagToTask(id, tagId);
		return ResponseEntity.ok(updatedTask);
	}

	@DeleteMapping("/{id}")
	public ResponseEntity<Void> deleteTask(@PathVariable UUID id) {
		service.deleteTask(id);
		return ResponseEntity.noContent().build();
	}

	@GetMapping("/{id}")
	public ResponseEntity<TaskResp> getTaskById(@PathVariable UUID id) {
		TaskResp task = service.getTaskById(id);
		return ResponseEntity.ok(task);
	}

	@GetMapping("/list/{id}")
	public ResponseEntity<List<TaskResp>> getAllTasksByList(@PathVariable UUID id) {
		List<TaskResp> tasks = service.getAllTasksByList(id);
		return ResponseEntity.ok(tasks);
	}

	@GetMapping("/filter/date")
	public ResponseEntity<List<TaskResp>> searchTasksByDate(@RequestBody TaskDateDto dto) {
		List<TaskResp> tasks = service.getTasksWithDueDateBetween(dto);
		return ResponseEntity.ok(tasks);
	}

	@GetMapping("/search/{query}")
	public ResponseEntity<List<TaskResp>> searchTasksBySpaceAndName(@PathVariable String query) {
		List<TaskResp> tasks = service.searchTasks(query);
		return ResponseEntity.ok(tasks);
	}

	@PutMapping("/assign/type")
	public ResponseEntity<GlobalResp> assignStatuses(@Valid @RequestBody TypeAssignmentReq req) {
		return ResponseEntity.ok(service.assignTypeToTask(req));
	}
}