package com.data.todoApp.Controller;

import java.time.LocalDate;
import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.data.todoApp.Dto.TaskSummaryResponse;
import com.data.todoApp.Entity.ToDoEntity;
import com.data.todoApp.Entity.ToDoEntity.TaskPriority;
import com.data.todoApp.Entity.ToDoEntity.TaskStatus;
import com.data.todoApp.Service.ToDoAppService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/todoapp")
@Tag(name = "Daily Tasks", description = "Endpoints for assigning, retrieving, updating, searching, and deleting daily tasks")
public class ToDoController {

	private final ToDoAppService service;

	public ToDoController(ToDoAppService service) {
		this.service = service;
	}

	@Operation(summary = "Create a new task for the day")
	@PostMapping("/createtasks")
	public ResponseEntity<String> createTaskInfo(@Valid @RequestBody ToDoEntity entity) {
		return ResponseEntity.status(HttpStatus.CREATED).body(service.createTaskInfo(entity));
	}

	@Operation(summary = "Create multiple tasks in bulk")
	@PostMapping("/createtasks/bulk")
	public ResponseEntity<List<ToDoEntity>> createTasksBulk(@Valid @RequestBody List<@Valid ToDoEntity> entities) {
		return ResponseEntity.status(HttpStatus.CREATED).body(service.createTasksBulk(entities));
	}

	@Operation(summary = "Retrieve all tasks")
	@GetMapping("/getalltasks")
	public List<ToDoEntity> getAllTasks() {
		return service.getAllTasks();
	}

	@Operation(summary = "Retrieve a task by ID")
	@GetMapping("/gettasksbyid/{id}")
	public ToDoEntity getTaskById(@PathVariable int id) {
		return service.getTaskById(id);
	}

	@Operation(summary = "Retrieve tasks by user name")
	@GetMapping("/gettasksbyname/{name}")
	public List<ToDoEntity> getTaskByName(@PathVariable String name) {
		return service.getTaskByName(name);
	}

	@Operation(summary = "Retrieve tasks by user age")
	@GetMapping("/gettasksbyage/{age}")
	public List<ToDoEntity> getTaskByAge(@PathVariable int age) {
		return service.getTasksByAge(age);
	}

	@Operation(summary = "Retrieve tasks by user task description")
	@GetMapping("/gettasksbyusertasks/{todo_task}")
	public List<ToDoEntity> getTasksByUserTasks(@PathVariable("todo_task") String todoTask) {
		return service.getTasksByUserTasks(todoTask);
	}

	@Operation(summary = "Retrieve paginated tasks")
	@GetMapping("/gettasks")
	public Page<ToDoEntity> getTasks(
			@RequestParam(defaultValue = "0") int page,
			@RequestParam(defaultValue = "10") int size) {
		return service.getTasks(page, size);
	}

	@Operation(summary = "Sort all tasks by ID")
	@GetMapping("/sorttasksbyid")
	public List<ToDoEntity> sortById() {
		return service.sortById();
	}

	@Operation(summary = "Sort all tasks by name")
	@GetMapping("/sorttasksbyname")
	public List<ToDoEntity> sortByName() {
		return service.sortByName();
	}

	@Operation(summary = "Sort all tasks by age (descending)")
	@GetMapping("/sorttasksbyage")
	public List<ToDoEntity> sortByAge() {
		return service.sortByAge();
	}

	@Operation(summary = "Sort all tasks by task name")
	@GetMapping("/sorttasksbyusertasks")
	public List<ToDoEntity> sortByTasks() {
		return service.sortByTasks();
	}

	@Operation(summary = "Retrieve tasks by status")
	@GetMapping("/gettasksbystatus/{status}")
	public List<ToDoEntity> getTasksByStatus(@PathVariable TaskStatus status) {
		return service.getTasksByStatus(status);
	}

	@Operation(summary = "Retrieve tasks by priority")
	@GetMapping("/tasks/priority/{priority}")
	public List<ToDoEntity> getTasksByPriority(@PathVariable TaskPriority priority) {
		return service.getTasksByPriority(priority);
	}

	@Operation(summary = "Retrieve tasks by category")
	@GetMapping("/tasks/category/{category}")
	public List<ToDoEntity> getTasksByCategory(@PathVariable String category) {
		return service.getTasksByCategory(category);
	}

	@Operation(summary = "Retrieve tasks due today")
	@GetMapping("/tasks/today")
	public List<ToDoEntity> getTasksDueToday() {
		return service.getTasksDueToday();
	}

	@Operation(summary = "Retrieve overdue unclosed tasks")
	@GetMapping("/tasks/overdue")
	public List<ToDoEntity> getOverdueTasks() {
		return service.getOverdueTasks();
	}

	@Operation(summary = "Retrieve upcoming tasks within the next N days")
	@GetMapping("/tasks/upcoming")
	public List<ToDoEntity> getUpcomingTasks(@RequestParam(defaultValue = "7") int days) {
		return service.getUpcomingTasks(days);
	}

	@Operation(summary = "Search and filter tasks with pagination and sorting")
	@GetMapping("/tasks/search")
	public Page<ToDoEntity> searchTasks(
			@RequestParam(required = false) String keyword,
			@RequestParam(required = false) TaskStatus status,
			@RequestParam(required = false) TaskPriority priority,
			@RequestParam(required = false) String category,
			@RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dueDate,
			@RequestParam(defaultValue = "0") int page,
			@RequestParam(defaultValue = "10") int size,
			@RequestParam(defaultValue = "id") String sortBy,
			@RequestParam(defaultValue = "asc") String direction) {
		return service.searchTasks(keyword, status, priority, category, dueDate, page, size, sortBy, direction);
	}

	@Operation(summary = "Get daily task analytics and completion summary")
	@GetMapping("/tasks/summary")
	public TaskSummaryResponse getTaskSummary() {
		return service.getTaskSummary();
	}

	@Operation(summary = "Update a task by ID")
	@PutMapping("/updatetasksbyid/{id}")
	public String updateTasksById(@PathVariable int id, @Valid @RequestBody ToDoEntity todo) {
		return service.updateTasksByUserId(id, todo);
	}

	@Operation(summary = "Update tasks by user name")
	@PutMapping("/updatetasksbyname/{name}")
	public String updateTasksByName(@PathVariable String name, @Valid @RequestBody ToDoEntity todo) {
		return service.updateTasksByUserName(name, todo);
	}

	@Operation(summary = "Update tasks by task description")
	@PutMapping("/updatetasksbyusertasks/{todo_task}")
	public String updateTasksByUserTasks(
			@PathVariable("todo_task") String todoTask,
			@Valid @RequestBody ToDoEntity todo) {
		return service.updateTasksByUserTasks(todoTask, todo);
	}

	@Operation(summary = "Partially update a task status")
	@PatchMapping("/tasks/{id}/status")
	public ToDoEntity updateTaskStatus(@PathVariable int id, @RequestParam TaskStatus status) {
		return service.updateTaskStatus(id, status);
	}

	@Operation(summary = "Mark a task as completed (CLOSED)")
	@PatchMapping("/tasks/{id}/complete")
	public ToDoEntity completeTask(@PathVariable int id) {
		return service.completeTask(id);
	}

	@Operation(summary = "Partially update a task priority")
	@PatchMapping("/tasks/{id}/priority")
	public ToDoEntity updateTaskPriority(@PathVariable int id, @RequestParam TaskPriority priority) {
		return service.updateTaskPriority(id, priority);
	}

	@Operation(summary = "Delete all tasks")
	@DeleteMapping("/deletealltasks")
	public String deleteAllTasks() {
		return service.deleteAllTasks();
	}

	@Operation(summary = "Delete a task by ID")
	@DeleteMapping("/deletetasksbyid/{id}")
	public String deleteByUserId(@PathVariable int id) {
		return service.deleteByUserId(id);
	}

	@Operation(summary = "Delete tasks by user name")
	@DeleteMapping("/deletetasksbyname/{name}")
	public String deleteByUserName(@PathVariable String name) {
		return service.deleteByUserName(name);
	}

	@Operation(summary = "Delete tasks by age")
	@DeleteMapping("/deletetasksbyage/{age}")
	public String deleteByUserAge(@PathVariable int age) {
		return service.deleteByUserAge(age);
	}

	@Operation(summary = "Delete tasks by user task description")
	@DeleteMapping("/deletebyusertasks/{todo_task}")
	public String deleteByUserTasks(@PathVariable("todo_task") String todoTask) {
		return service.deleteByUserTasks(todoTask);
	}

	@Operation(summary = "Delete all closed/completed tasks")
	@DeleteMapping("/tasks/closed")
	public String deleteClosedTasks() {
		return service.deleteClosedTasks();
	}
}
