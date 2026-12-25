package com.data.todoApp.Dto;

import java.util.Map;

import com.data.todoApp.Entity.ToDoEntity.TaskPriority;
import com.data.todoApp.Entity.ToDoEntity.TaskStatus;

public class TaskSummaryResponse {

	private long totalTasks;
	private long completedTasks;
	private long pendingTasks;
	private long overdueTasks;
	private long dueTodayTasks;
	private double completionRatePercentage;
	private Map<TaskStatus, Long> countByStatus;
	private Map<TaskPriority, Long> countByPriority;

	public TaskSummaryResponse() {
	}

	public TaskSummaryResponse(
			long totalTasks,
			long completedTasks,
			long pendingTasks,
			long overdueTasks,
			long dueTodayTasks,
			double completionRatePercentage,
			Map<TaskStatus, Long> countByStatus,
			Map<TaskPriority, Long> countByPriority) {
		this.totalTasks = totalTasks;
		this.completedTasks = completedTasks;
		this.pendingTasks = pendingTasks;
		this.overdueTasks = overdueTasks;
		this.dueTodayTasks = dueTodayTasks;
		this.completionRatePercentage = completionRatePercentage;
		this.countByStatus = countByStatus;
		this.countByPriority = countByPriority;
	}

	public long getTotalTasks() {
		return totalTasks;
	}

	public void setTotalTasks(long totalTasks) {
		this.totalTasks = totalTasks;
	}

	public long getCompletedTasks() {
		return completedTasks;
	}

	public void setCompletedTasks(long completedTasks) {
		this.completedTasks = completedTasks;
	}

	public long getPendingTasks() {
		return pendingTasks;
	}

	public void setPendingTasks(long pendingTasks) {
		this.pendingTasks = pendingTasks;
	}

	public long getOverdueTasks() {
		return overdueTasks;
	}

	public void setOverdueTasks(long overdueTasks) {
		this.overdueTasks = overdueTasks;
	}

	public long getDueTodayTasks() {
		return dueTodayTasks;
	}

	public void setDueTodayTasks(long dueTodayTasks) {
		this.dueTodayTasks = dueTodayTasks;
	}

	public double getCompletionRatePercentage() {
		return completionRatePercentage;
	}

	public void setCompletionRatePercentage(double completionRatePercentage) {
		this.completionRatePercentage = completionRatePercentage;
	}

	public Map<TaskStatus, Long> getCountByStatus() {
		return countByStatus;
	}

	public void setCountByStatus(Map<TaskStatus, Long> countByStatus) {
		this.countByStatus = countByStatus;
	}

	public Map<TaskPriority, Long> getCountByPriority() {
		return countByPriority;
	}

	public void setCountByPriority(Map<TaskPriority, Long> countByPriority) {
		this.countByPriority = countByPriority;
	}
}
