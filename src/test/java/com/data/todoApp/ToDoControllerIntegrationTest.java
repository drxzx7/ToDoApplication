package com.data.todoApp;

import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.notNullValue;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.LocalDate;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import com.data.todoApp.Entity.ToDoEntity;
import com.data.todoApp.Entity.ToDoEntity.TaskPriority;
import com.data.todoApp.Entity.ToDoEntity.TaskStatus;
import com.data.todoApp.Repository.ToDoRepository;

@SpringBootTest
@AutoConfigureMockMvc
class ToDoControllerIntegrationTest {

	@Autowired
	private MockMvc mockMvc;

	@Autowired
	private ToDoRepository repo;

	@BeforeEach
	void cleanUp() {
		repo.deleteAll();
	}

	private ToDoEntity buildTask(
			String name,
			int age,
			String title,
			String todoTask,
			TaskStatus status,
			TaskPriority priority,
			String category,
			LocalDate dueDate) {
		ToDoEntity entity = new ToDoEntity();
		entity.setName(name);
		entity.setAge(age);
		entity.setTitle(title);
		entity.setDescription("Details for " + title);
		entity.setTodoTask(todoTask);
		entity.setStatus(status);
		entity.setPriority(priority);
		entity.setCategory(category);
		entity.setDueDate(dueDate);
		entity.setTodoTotalNoOfTasksPerDay(3);
		entity.setTodoProfession("Software Engineer");
		entity.setTodoRole("Backend Developer");
		return entity;
	}

	@Test
	void createTask_setsDefaultsAndReturnsCreated() throws Exception {
		LocalDate today = LocalDate.now();
		String payload = """
				{
				  "name": "Alice",
				  "age": 25,
				  "title": "Morning Standup",
				  "description": "Sync with team",
				  "todoTask": "Attend daily standup",
				  "dueDate": "%s",
				  "todoTotalNoOfTasksPerDay": 4,
				  "todoProfession": "Developer",
				  "todoRole": "Backend"
				}
				""".formatted(today);

		mockMvc.perform(post("/todoapp/createtasks")
				.contentType(MediaType.APPLICATION_JSON)
				.content(payload))
				.andExpect(status().isCreated())
				.andExpect(content().string("TASKS CREATED SUCCESSFULLY"));

		List<ToDoEntity> saved = repo.findAll();
		assertEquals(1, saved.size());
		ToDoEntity task = saved.get(0);
		assertEquals(TaskStatus.NEW, task.getStatus());
		assertEquals(TaskPriority.MEDIUM, task.getPriority());
		assertEquals("General", task.getCategory());
		assertEquals(today.getDayOfMonth(), task.getTodoDay());
		assertEquals(today.getMonthValue(), task.getTodoMonth());
		assertEquals(today.getYear(), task.getTodoYear());
	}

	@Test
	void createTask_blankName_returnsBadRequestWithValidationError() throws Exception {
		String payload = """
				{
				  "name": "",
				  "age": 22,
				  "title": "Invalid task"
				}
				""";

		mockMvc.perform(post("/todoapp/createtasks")
				.contentType(MediaType.APPLICATION_JSON)
				.content(payload))
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.status", is(400)))
				.andExpect(jsonPath("$.validationErrors.name", notNullValue()));
	}

	@Test
	void bulkCreateTasks_createsMultipleTasks() throws Exception {
		String payload = """
				[
				  {"name": "Bob", "age": 28, "title": "Code Review", "todoTask": "Review PRs", "priority": "HIGH", "category": "Work"},
				  {"name": "Bob", "age": 28, "title": "Gym", "todoTask": "Evening workout", "priority": "LOW", "category": "Health"}
				]
				""";

		mockMvc.perform(post("/todoapp/createtasks/bulk")
				.contentType(MediaType.APPLICATION_JSON)
				.content(payload))
				.andExpect(status().isCreated())
				.andExpect(jsonPath("$", hasSize(2)))
				.andExpect(jsonPath("$[0].priority", is("HIGH")))
				.andExpect(jsonPath("$[1].category", is("Health")));
	}

	@Test
	void getTasksByName_andNotFound_workProperly() throws Exception {
		repo.save(buildTask("Alice", 24, "Task 1", "Write API", TaskStatus.NEW, TaskPriority.HIGH, "Work", LocalDate.now()));
		repo.save(buildTask("Alice", 24, "Task 2", "Write Tests", TaskStatus.IN_PROGRESS, TaskPriority.MEDIUM, "Work", LocalDate.now()));

		mockMvc.perform(get("/todoapp/gettasksbyname/alice"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$", hasSize(2)));

		mockMvc.perform(get("/todoapp/gettasksbyid/99999"))
				.andExpect(status().isNotFound())
				.andExpect(jsonPath("$.status", is(404)));
	}

	@Test
	void sortingAndPagination_workWithoutErrors() throws Exception {
		repo.save(buildTask("Charlie", 30, "Zebra", "Zebra task", TaskStatus.NEW, TaskPriority.LOW, "Work", LocalDate.now()));
		repo.save(buildTask("Alice", 22, "Alpha", "Alpha task", TaskStatus.IN_PROGRESS, TaskPriority.HIGH, "Personal", LocalDate.now()));

		mockMvc.perform(get("/todoapp/sorttasksbyusertasks"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$[0].todoTask", is("Alpha task")))
				.andExpect(jsonPath("$[1].todoTask", is("Zebra task")));

		mockMvc.perform(get("/todoapp/gettasks").param("page", "0").param("size", "1"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.content", hasSize(1)))
				.andExpect(jsonPath("$.totalElements", is(2)));
	}

	@Test
	void scheduleFiltersSearchAndSummary_workCorrectly() throws Exception {
		LocalDate today = LocalDate.now();
		repo.save(buildTask("Alice", 25, "Due Today", "Finish docs", TaskStatus.IN_PROGRESS, TaskPriority.URGENT, "Work", today));
		repo.save(buildTask("Bob", 27, "Overdue Item", "Pay bills", TaskStatus.ASSIGNED, TaskPriority.HIGH, "Personal", today.minusDays(2)));
		repo.save(buildTask("Cara", 29, "Done Item", "Clean desk", TaskStatus.CLOSED, TaskPriority.LOW, "Personal", today.plusDays(2)));

		mockMvc.perform(get("/todoapp/tasks/today"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$", hasSize(1)))
				.andExpect(jsonPath("$[0].title", is("Due Today")));

		mockMvc.perform(get("/todoapp/tasks/overdue"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$", hasSize(1)))
				.andExpect(jsonPath("$[0].title", is("Overdue Item")));

		mockMvc.perform(get("/todoapp/tasks/upcoming").param("days", "5"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$", hasSize(2)));

		mockMvc.perform(get("/todoapp/tasks/search")
				.param("keyword", "docs")
				.param("priority", "URGENT")
				.param("category", "work"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.content", hasSize(1)))
				.andExpect(jsonPath("$.content[0].name", is("Alice")));

		mockMvc.perform(get("/todoapp/tasks/summary"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.totalTasks", is(3)))
				.andExpect(jsonPath("$.completedTasks", is(1)))
				.andExpect(jsonPath("$.pendingTasks", is(2)))
				.andExpect(jsonPath("$.overdueTasks", is(1)))
				.andExpect(jsonPath("$.dueTodayTasks", is(1)));
	}

	@Test
	void updatePatchAndDeleteEndpoints_workEndToEnd() throws Exception {
		ToDoEntity saved = repo.save(buildTask("Alice", 25, "Initial", "Initial task", TaskStatus.NEW, TaskPriority.LOW, "Work", LocalDate.now()));

		mockMvc.perform(patch("/todoapp/tasks/{id}/priority", saved.getId())
				.param("priority", "URGENT"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.priority", is("URGENT")));

		mockMvc.perform(patch("/todoapp/tasks/{id}/complete", saved.getId()))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.status", is("CLOSED")))
				.andExpect(jsonPath("$.completedAt", notNullValue()));

		String updateBody = """
				{
				  "name": "Alice",
				  "age": 26,
				  "title": "Updated Title",
				  "description": "Updated description",
				  "status": "IN_PROGRESS",
				  "priority": "HIGH",
				  "category": "Work",
				  "todoTask": "Updated task"
				}
				""";

		mockMvc.perform(put("/todoapp/updatetasksbyid/{id}", saved.getId())
				.contentType(MediaType.APPLICATION_JSON)
				.content(updateBody))
				.andExpect(status().isOk())
				.andExpect(content().string("UPDATED BY TASK ID SUCCESSFULLY"));

		mockMvc.perform(delete("/todoapp/deletetasksbyname/Alice"))
				.andExpect(status().isOk())
				.andExpect(content().string("DELETED TASK INFO BY NAME SUCCESSFULLY"));

		assertEquals(0, repo.count());
	}

	@Test
	void deleteClosedTasks_removesOnlyClosedTasks() throws Exception {
		repo.save(buildTask("Alice", 25, "Open", "Open task", TaskStatus.NEW, TaskPriority.MEDIUM, "Work", LocalDate.now()));
		repo.save(buildTask("Bob", 26, "Closed", "Closed task", TaskStatus.CLOSED, TaskPriority.MEDIUM, "Work", LocalDate.now()));

		mockMvc.perform(delete("/todoapp/tasks/closed"))
				.andExpect(status().isOk())
				.andExpect(content().string("DELETED 1 CLOSED TASK(S) SUCCESSFULLY"));

		assertEquals(1, repo.count());
	}
}
