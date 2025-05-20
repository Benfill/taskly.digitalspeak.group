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

import group.digitalspeak.taskly.dto.request.TaskListReq;
import group.digitalspeak.taskly.dto.response.TaskListResp;
import group.digitalspeak.taskly.service.ITaskListService;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/task-lists")
@Validated
public class TaskListController {
	@Autowired
	private ITaskListService service;

	@PostMapping
	public ResponseEntity<TaskListResp> createTaskList(@Valid @RequestBody TaskListReq TaskList) {
		TaskListResp createdTaskList = service.createList(TaskList);
		return new ResponseEntity<>(createdTaskList, HttpStatus.CREATED);
	}

	@PutMapping("/{id}")
	public ResponseEntity<TaskListResp> updateTaskList(@PathVariable UUID id,
			@Valid @RequestBody TaskListReq TaskList) {
		TaskListResp updatedTaskList = service.updateList(id, TaskList);
		return ResponseEntity.ok(updatedTaskList);
	}

	@DeleteMapping("/{id}")
	public ResponseEntity<Void> deleteTaskList(@PathVariable UUID id) {
		service.deleteList(id);
		return ResponseEntity.noContent().build();
	}

	@GetMapping("/{id}")
	public ResponseEntity<TaskListResp> getTaskListById(@PathVariable UUID id) {
		TaskListResp TaskList = service.getListById(id);
		return ResponseEntity.ok(TaskList);
	}

	@GetMapping("/Folder/{id}")
	public ResponseEntity<List<TaskListResp>> getAllTaskListsByFolder(@PathVariable UUID id) {
		List<TaskListResp> TaskLists = service.getAllListsByFolder(id);
		return ResponseEntity.ok(TaskLists);
	}

	@GetMapping("/space/{id}")
	public ResponseEntity<List<TaskListResp>> searchTaskListsByName(@PathVariable UUID id) {
		List<TaskListResp> TaskLists = service.getAllListsBySpace(id);
		return ResponseEntity.ok(TaskLists);
	}
}
