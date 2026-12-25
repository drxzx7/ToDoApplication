package com.data.todoApp.Repository;

import java.time.LocalDate;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import com.data.todoApp.Entity.ToDoEntity;
import com.data.todoApp.Entity.ToDoEntity.TaskPriority;
import com.data.todoApp.Entity.ToDoEntity.TaskStatus;

@Repository
public interface ToDoRepository extends JpaRepository<ToDoEntity, Integer>, JpaSpecificationExecutor<ToDoEntity> {

	List<ToDoEntity> findByNameIgnoreCase(String name);

	List<ToDoEntity> findByAge(int age);

	List<ToDoEntity> findByTodoTaskIgnoreCase(String todoTask);

	List<ToDoEntity> findByStatus(TaskStatus status);

	List<ToDoEntity> findByPriority(TaskPriority priority);

	List<ToDoEntity> findByCategoryIgnoreCase(String category);

	List<ToDoEntity> findByDueDate(LocalDate dueDate);

	List<ToDoEntity> findByDueDateBeforeAndStatusNot(LocalDate date, TaskStatus status);

	List<ToDoEntity> findByDueDateBetween(LocalDate startDate, LocalDate endDate);

	long countByStatus(TaskStatus status);

	long countByPriority(TaskPriority priority);

	long countByDueDate(LocalDate dueDate);

	long countByDueDateBeforeAndStatusNot(LocalDate date, TaskStatus status);

	boolean existsByNameIgnoreCase(String name);

	boolean existsByAge(int age);

	boolean existsByTodoTaskIgnoreCase(String todoTask);

	void deleteByNameIgnoreCase(String name);

	void deleteByAge(int age);

	void deleteByTodoTaskIgnoreCase(String todoTask);

	long deleteByStatus(TaskStatus status);
}
