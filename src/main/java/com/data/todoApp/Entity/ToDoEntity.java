package com.data.todoApp.Entity;

import java.time.LocalDate;
import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;

@Entity
@Table(name = "todoapp")
public class ToDoEntity {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Integer id;

	@NotBlank(message = "Name must not be blank")
	private String name;

	@Min(value = 0, message = "Age must be zero or positive")
	private Integer age = 0;

	private String title;

	@Column(length = 1000)
	private String description;

	@Enumerated(EnumType.STRING)
	private TaskStatus status;

	@Enumerated(EnumType.STRING)
	private TaskPriority priority;

	private String category;

	private LocalDate dueDate;

	private LocalDate createdAt;

	private LocalDateTime updatedAt;

	private LocalDateTime completedAt;

	@Column(name = "todo_task")
	private String todoTask;

	@Min(value = 0, message = "Total tasks per day must be zero or positive")
	@Column(name = "todo_total_no_of_tasks_per_day")
	private Integer todoTotalNoOfTasksPerDay = 0;

	@Column(name = "todo_dob")
	private String todoDob;

	@Column(name = "todo_profession")
	private String todoProfession;

	@Column(name = "todo_role")
	private String todoRole;

	@Column(name = "todo_day")
	private Integer todoDay = 0;

	@Column(name = "todo_month")
	private Integer todoMonth = 0;

	@Column(name = "todo_year")
	private Integer todoYear = 0;

	public enum TaskStatus {
		NEW,
		ASSIGNED,
		IN_PROGRESS,
		ON_HOLD,
		TO_BE_SCHEDULE,
		CLOSED
	}

	public enum TaskPriority {
		LOW,
		MEDIUM,
		HIGH,
		URGENT
	}

	public ToDoEntity() {
	}

	public ToDoEntity(
			Integer id,
			@NotBlank(message = "Name must not be blank") String name,
			Integer age,
			String title,
			String description,
			TaskStatus status,
			LocalDate dueDate,
			LocalDate createdAt,
			String todoTask,
			Integer todoTotalNoOfTasksPerDay,
			String todoDob,
			String todoProfession,
			String todoRole,
			Integer todoDay,
			Integer todoMonth,
			Integer todoYear) {
		this.id = id;
		this.name = name;
		this.age = age;
		this.title = title;
		this.description = description;
		this.status = status;
		this.dueDate = dueDate;
		this.createdAt = createdAt;
		this.todoTask = todoTask;
		this.todoTotalNoOfTasksPerDay = todoTotalNoOfTasksPerDay;
		this.todoDob = todoDob;
		this.todoProfession = todoProfession;
		this.todoRole = todoRole;
		this.todoDay = todoDay;
		this.todoMonth = todoMonth;
		this.todoYear = todoYear;
	}

	@PrePersist
	public void onCreate() {
		if (this.age == null) {
			this.age = 0;
		}
		if (this.todoTotalNoOfTasksPerDay == null) {
			this.todoTotalNoOfTasksPerDay = 0;
		}
		if (this.todoDay == null) {
			this.todoDay = 0;
		}
		if (this.todoMonth == null) {
			this.todoMonth = 0;
		}
		if (this.todoYear == null) {
			this.todoYear = 0;
		}
		if (this.createdAt == null) {
			this.createdAt = LocalDate.now();
		}
		this.updatedAt = LocalDateTime.now();
		if (this.status == null) {
			this.status = TaskStatus.NEW;
		}
		if (this.priority == null) {
			this.priority = TaskPriority.MEDIUM;
		}
		if (this.category == null || this.category.isBlank()) {
			this.category = "General";
		}
		if (this.dueDate != null && this.todoDay == 0 && this.todoMonth == 0 && this.todoYear == 0) {
			this.todoDay = this.dueDate.getDayOfMonth();
			this.todoMonth = this.dueDate.getMonthValue();
			this.todoYear = this.dueDate.getYear();
		}
		if (this.status == TaskStatus.CLOSED && this.completedAt == null) {
			this.completedAt = LocalDateTime.now();
		}
	}

	@PreUpdate
	public void onUpdate() {
		this.updatedAt = LocalDateTime.now();
		if (this.status == TaskStatus.CLOSED && this.completedAt == null) {
			this.completedAt = LocalDateTime.now();
		} else if (this.status != null && this.status != TaskStatus.CLOSED) {
			this.completedAt = null;
		}
	}

	public Integer getId() {
		return id;
	}

	public void setId(Integer id) {
		this.id = id;
	}

	public String getName() {
		return name;
	}

	public void setName(String name) {
		this.name = name;
	}

	public Integer getAge() {
		return age;
	}

	public void setAge(Integer age) {
		this.age = age;
	}

	public String getTitle() {
		return title;
	}

	public void setTitle(String title) {
		this.title = title;
	}

	public String getDescription() {
		return description;
	}

	public void setDescription(String description) {
		this.description = description;
	}

	public TaskStatus getStatus() {
		return status;
	}

	public void setStatus(TaskStatus status) {
		this.status = status;
	}

	public TaskPriority getPriority() {
		return priority;
	}

	public void setPriority(TaskPriority priority) {
		this.priority = priority;
	}

	public String getCategory() {
		return category;
	}

	public void setCategory(String category) {
		this.category = category;
	}

	public LocalDate getDueDate() {
		return dueDate;
	}

	public void setDueDate(LocalDate dueDate) {
		this.dueDate = dueDate;
	}

	public LocalDate getCreatedAt() {
		return createdAt;
	}

	public void setCreatedAt(LocalDate createdAt) {
		this.createdAt = createdAt;
	}

	public LocalDateTime getUpdatedAt() {
		return updatedAt;
	}

	public void setUpdatedAt(LocalDateTime updatedAt) {
		this.updatedAt = updatedAt;
	}

	public LocalDateTime getCompletedAt() {
		return completedAt;
	}

	public void setCompletedAt(LocalDateTime completedAt) {
		this.completedAt = completedAt;
	}

	public String getTodoTask() {
		return todoTask;
	}

	public void setTodoTask(String todoTask) {
		this.todoTask = todoTask;
	}

	public Integer getTodoTotalNoOfTasksPerDay() {
		return todoTotalNoOfTasksPerDay;
	}

	public void setTodoTotalNoOfTasksPerDay(Integer todoTotalNoOfTasksPerDay) {
		this.todoTotalNoOfTasksPerDay = todoTotalNoOfTasksPerDay;
	}

	public String getTodoDob() {
		return todoDob;
	}

	public void setTodoDob(String todoDob) {
		this.todoDob = todoDob;
	}

	public String getTodoProfession() {
		return todoProfession;
	}

	public void setTodoProfession(String todoProfession) {
		this.todoProfession = todoProfession;
	}

	public String getTodoRole() {
		return todoRole;
	}

	public void setTodoRole(String todoRole) {
		this.todoRole = todoRole;
	}

	public Integer getTodoDay() {
		return todoDay;
	}

	public void setTodoDay(Integer todoDay) {
		this.todoDay = todoDay;
	}

	public Integer getTodoMonth() {
		return todoMonth;
	}

	public void setTodoMonth(Integer todoMonth) {
		this.todoMonth = todoMonth;
	}

	public Integer getTodoYear() {
		return todoYear;
	}

	public void setTodoYear(Integer todoYear) {
		this.todoYear = todoYear;
	}
}
