package com.data.todoApp.Service;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.data.todoApp.Dto.TaskSummaryResponse;
import com.data.todoApp.Entity.ToDoEntity;
import com.data.todoApp.Entity.ToDoEntity.TaskPriority;
import com.data.todoApp.Entity.ToDoEntity.TaskStatus;
import com.data.todoApp.ExceptionHandling.IdNotFoundException;
import com.data.todoApp.ExceptionHandling.NameNotFoundException;
import com.data.todoApp.ExceptionHandling.TaskNotFoundException;
import com.data.todoApp.Repository.ToDoRepository;

import jakarta.persistence.criteria.Predicate;

@Service
public class ToDoAppService {

	private static final Set<String> ALLOWED_SORT_FIELDS = Set.of(
			"id", "name", "age", "title", "status", "priority", "category", "dueDate", "createdAt", "todoTask");

	private final ToDoRepository repo;

	public ToDoAppService(ToDoRepository repo) {
		this.repo = repo;
	}

	@Transactional
	public String createTaskInfo(ToDoEntity todo) {
		repo.save(todo);
		return "TASKS CREATED SUCCESSFULLY";
	}

	@Transactional
	public List<ToDoEntity> createTasksBulk(List<ToDoEntity> todos) {
		if (todos == null || todos.isEmpty()) {
			throw new IllegalArgumentException("Task list must not be empty");
		}
		return repo.saveAll(todos);
	}

	public List<ToDoEntity> getAllTasks() {
		return repo.findAll();
	}

	public ToDoEntity getTaskById(int id) {
		return repo.findById(id)
				.orElseThrow(() -> new IdNotFoundException("TASK INFO NOT FOUND FOR ID: " + id));
	}

	public List<ToDoEntity> getTaskByName(String name) {
		List<ToDoEntity> tasks = repo.findByNameIgnoreCase(name);
		if (tasks.isEmpty()) {
			throw new NameNotFoundException("TASK INFO NOT FOUND FOR NAME: " + name);
		}
		return tasks;
	}

	public List<ToDoEntity> getTasksByAge(int age) {
		return repo.findByAge(age);
	}

	public List<ToDoEntity> getTasksByUserTasks(String todoTask) {
		List<ToDoEntity> tasks = repo.findByTodoTaskIgnoreCase(todoTask);
		if (tasks.isEmpty()) {
			throw new TaskNotFoundException("TASK INFO NOT FOUND FOR USER TASK: " + todoTask);
		}
		return tasks;
	}

	public List<ToDoEntity> getTasksByStatus(TaskStatus status) {
		return repo.findByStatus(status);
	}

	public List<ToDoEntity> getTasksByPriority(TaskPriority priority) {
		return repo.findByPriority(priority);
	}

	public List<ToDoEntity> getTasksByCategory(String category) {
		return repo.findByCategoryIgnoreCase(category);
	}

	public List<ToDoEntity> getTasksDueToday() {
		return repo.findByDueDate(LocalDate.now());
	}

	public List<ToDoEntity> getOverdueTasks() {
		return repo.findByDueDateBeforeAndStatusNot(LocalDate.now(), TaskStatus.CLOSED);
	}

	public List<ToDoEntity> getUpcomingTasks(int days) {
		if (days < 0) {
			throw new IllegalArgumentException("Days must be zero or positive");
		}
		LocalDate today = LocalDate.now();
		return repo.findByDueDateBetween(today, today.plusDays(days));
	}

	public Page<ToDoEntity> searchTasks(
			String keyword,
			TaskStatus status,
			TaskPriority priority,
			String category,
			LocalDate dueDate,
			int page,
			int size,
			String sortBy,
			String direction) {
		validatePagination(page, size);
		String safeSortField = ALLOWED_SORT_FIELDS.contains(sortBy) ? sortBy : "id";
		Sort.Direction sortDirection = "desc".equalsIgnoreCase(direction) ? Sort.Direction.DESC : Sort.Direction.ASC;
		PageRequest pageable = PageRequest.of(page, size, Sort.by(sortDirection, safeSortField));

		Specification<ToDoEntity> spec = (root, query, cb) -> {
			List<Predicate> predicates = new ArrayList<>();
			if (keyword != null && !keyword.isBlank()) {
				String pattern = "%" + keyword.trim().toLowerCase() + "%";
				predicates.add(cb.or(
						cb.like(cb.lower(root.get("name")), pattern),
						cb.like(cb.lower(cb.coalesce(root.get("title"), "")), pattern),
						cb.like(cb.lower(cb.coalesce(root.get("description"), "")), pattern),
						cb.like(cb.lower(cb.coalesce(root.get("todoTask"), "")), pattern),
						cb.like(cb.lower(cb.coalesce(root.get("category"), "")), pattern)));
			}
			if (status != null) {
				predicates.add(cb.equal(root.get("status"), status));
			}
			if (priority != null) {
				predicates.add(cb.equal(root.get("priority"), priority));
			}
			if (category != null && !category.isBlank()) {
				predicates.add(cb.equal(cb.lower(root.get("category")), category.trim().toLowerCase()));
			}
			if (dueDate != null) {
				predicates.add(cb.equal(root.get("dueDate"), dueDate));
			}
			return cb.and(predicates.toArray(new Predicate[0]));
		};

		return repo.findAll(spec, pageable);
	}

	public TaskSummaryResponse getTaskSummary() {
		long total = repo.count();
		long completed = repo.countByStatus(TaskStatus.CLOSED);
		long pending = total - completed;
		LocalDate today = LocalDate.now();
		long overdue = repo.countByDueDateBeforeAndStatusNot(today, TaskStatus.CLOSED);
		long dueToday = repo.countByDueDate(today);
		double completionRate = total == 0 ? 0.0 : Math.round((completed * 10000.0) / total) / 100.0;

		Map<TaskStatus, Long> statusCounts = new EnumMap<>(TaskStatus.class);
		for (TaskStatus s : TaskStatus.values()) {
			statusCounts.put(s, repo.countByStatus(s));
		}

		Map<TaskPriority, Long> priorityCounts = new EnumMap<>(TaskPriority.class);
		for (TaskPriority p : TaskPriority.values()) {
			priorityCounts.put(p, repo.countByPriority(p));
		}

		return new TaskSummaryResponse(
				total,
				completed,
				pending,
				overdue,
				dueToday,
				completionRate,
				statusCounts,
				priorityCounts);
	}

	@Transactional
	public String updateTasksByUserId(int id, ToDoEntity todo) {
		ToDoEntity existing = repo.findById(id)
				.orElseThrow(() -> new IdNotFoundException("TASK INFO NOT FOUND FOR ID: " + id));
		applyUpdates(existing, todo, true, true);
		repo.save(existing);
		return "UPDATED BY TASK ID SUCCESSFULLY";
	}

	@Transactional
	public String updateTasksByUserName(String name, ToDoEntity todo) {
		List<ToDoEntity> matches = repo.findByNameIgnoreCase(name);
		if (matches.isEmpty()) {
			throw new NameNotFoundException("TASK INFO NOT FOUND FOR NAME: " + name);
		}
		for (ToDoEntity existing : matches) {
			applyUpdates(existing, todo, false, true);
		}
		repo.saveAll(matches);
		return "UPDATED BY NAME SUCCESSFULLY";
	}

	@Transactional
	public String updateTasksByUserTasks(String todoTask, ToDoEntity todo) {
		List<ToDoEntity> matches = repo.findByTodoTaskIgnoreCase(todoTask);
		if (matches.isEmpty()) {
			throw new TaskNotFoundException("TASK INFO NOT FOUND FOR USER TASK: " + todoTask);
		}
		for (ToDoEntity existing : matches) {
			applyUpdates(existing, todo, true, false);
		}
		repo.saveAll(matches);
		return "UPDATED BY TASKS SUCCESSFULLY";
	}

	@Transactional
	public ToDoEntity updateTaskStatus(int id, TaskStatus status) {
		ToDoEntity existing = getTaskById(id);
		existing.setStatus(status);
		return repo.save(existing);
	}

	@Transactional
	public ToDoEntity completeTask(int id) {
		return updateTaskStatus(id, TaskStatus.CLOSED);
	}

	@Transactional
	public ToDoEntity updateTaskPriority(int id, TaskPriority priority) {
		ToDoEntity existing = getTaskById(id);
		existing.setPriority(priority);
		return repo.save(existing);
	}

	@Transactional
	public String deleteAllTasks() {
		repo.deleteAll();
		return "DELETED ALL TASKS INFO SUCCESSFULLY";
	}

	@Transactional
	public String deleteByUserId(int id) {
		if (!repo.existsById(id)) {
			throw new IdNotFoundException("TASK INFO NOT FOUND FOR ID: " + id);
		}
		repo.deleteById(id);
		return "DELETED TASK INFO BY ID SUCCESSFULLY";
	}

	@Transactional
	public String deleteByUserName(String name) {
		if (!repo.existsByNameIgnoreCase(name)) {
			throw new NameNotFoundException("TASK INFO NOT FOUND FOR NAME: " + name);
		}
		repo.deleteByNameIgnoreCase(name);
		return "DELETED TASK INFO BY NAME SUCCESSFULLY";
	}

	@Transactional
	public String deleteByUserAge(int age) {
		if (!repo.existsByAge(age)) {
			throw new TaskNotFoundException("TASK INFO NOT FOUND FOR AGE: " + age);
		}
		repo.deleteByAge(age);
		return "DELETED TASK INFO BY AGE SUCCESSFULLY";
	}

	@Transactional
	public String deleteByUserTasks(String todoTask) {
		if (!repo.existsByTodoTaskIgnoreCase(todoTask)) {
			throw new TaskNotFoundException("TASK INFO NOT FOUND FOR USER TASK: " + todoTask);
		}
		repo.deleteByTodoTaskIgnoreCase(todoTask);
		return "DELETED TASK INFO BY TASKS SUCCESSFULLY";
	}

	@Transactional
	public String deleteClosedTasks() {
		long deletedCount = repo.deleteByStatus(TaskStatus.CLOSED);
		return "DELETED " + deletedCount + " CLOSED TASK(S) SUCCESSFULLY";
	}

	public Page<ToDoEntity> getTasks(int page, int size) {
		validatePagination(page, size);
		return repo.findAll(PageRequest.of(page, size));
	}

	public List<ToDoEntity> sortById() {
		return repo.findAll(Sort.by("id"));
	}

	public List<ToDoEntity> sortByName() {
		return repo.findAll(Sort.by("name"));
	}

	public List<ToDoEntity> sortByAge() {
		return repo.findAll(Sort.by("age").descending());
	}

	public List<ToDoEntity> sortByTasks() {
		return repo.findAll(Sort.by("todoTask"));
	}

	private void applyUpdates(ToDoEntity target, ToDoEntity source, boolean updateName, boolean updateTodoTask) {
		if (updateName && source.getName() != null) {
			target.setName(source.getName());
		}
		if (source.getAge() != null) {
			target.setAge(source.getAge());
		}
		target.setTitle(source.getTitle());
		target.setDescription(source.getDescription());
		if (source.getStatus() != null) {
			target.setStatus(source.getStatus());
		}
		if (source.getPriority() != null) {
			target.setPriority(source.getPriority());
		}
		if (source.getCategory() != null && !source.getCategory().isBlank()) {
			target.setCategory(source.getCategory());
		}
		target.setDueDate(source.getDueDate());
		if (source.getCreatedAt() != null) {
			target.setCreatedAt(source.getCreatedAt());
		}
		if (updateTodoTask) {
			target.setTodoTask(source.getTodoTask());
		}
		if (source.getTodoTotalNoOfTasksPerDay() != null) {
			target.setTodoTotalNoOfTasksPerDay(source.getTodoTotalNoOfTasksPerDay());
		}
		target.setTodoDob(source.getTodoDob());
		target.setTodoProfession(source.getTodoProfession());
		target.setTodoRole(source.getTodoRole());
		if (source.getTodoYear() != null) {
			target.setTodoYear(source.getTodoYear());
		}
		if (source.getTodoMonth() != null) {
			target.setTodoMonth(source.getTodoMonth());
		}
		if (source.getTodoDay() != null) {
			target.setTodoDay(source.getTodoDay());
		}
	}

	private void validatePagination(int page, int size) {
		if (page < 0) {
			throw new IllegalArgumentException("Page index must not be negative");
		}
		if (size <= 0 || size > 100) {
			throw new IllegalArgumentException("Page size must be between 1 and 100");
		}
	}
}
