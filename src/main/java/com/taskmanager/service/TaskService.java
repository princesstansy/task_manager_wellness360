package com.taskmanager.service;

import com.taskmanager.exception.TaskNotFoundException;
import com.taskmanager.model.Task;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;
import java.util.stream.Collectors;

@Service
public class TaskService {
    // Map<username, Map<taskId, Task>>
    private final Map<String, Map<Long, Task>> userTasks = new ConcurrentHashMap<>();
    private final AtomicLong idGenerator = new AtomicLong(1);
    private static final ZoneId IST_ZONE = ZoneId.of("Asia/Kolkata");

    // ✅ Return all tasks for a specific user
    public List<Task> getAllTasks(String username) {
        return new ArrayList<>(userTasks.getOrDefault(username, Collections.emptyMap()).values());
    }

    // ✅ Get task by ID for a user
    public Task getTaskById(String username, Long id) {
        Map<Long, Task> tasks = userTasks.get(username);
        if (tasks == null || !tasks.containsKey(id)) {
            throw new TaskNotFoundException("Task with ID " + id + " not found for user " + username);
        }
        return tasks.get(id);
    }

    // ✅ Create a task for a specific user (controller sets username)
    public Task createTask(String username, Task task) {
        if (username == null || username.isBlank()) {
            throw new IllegalArgumentException("Username is missing — cannot create task.");
        }

        // Prevent due date in past
        if (task.getDueDate() != null) {
            LocalDate todayIST = LocalDate.now(IST_ZONE);
            if (task.getDueDate().isBefore(todayIST)) {
                throw new IllegalArgumentException("Due date cannot be in the past. Current date (IST): " + todayIST);
            }
        }

        Long id = idGenerator.getAndIncrement();
        task.setId(id);
        task.setUsername(username); // ← always use the username passed in
        task.setCreatedAt(LocalDateTime.now());
        task.setUpdatedAt(LocalDateTime.now());
        if (task.getStatus() == null) {
            task.setStatus(Task.TaskStatus.PENDING);
        }

        userTasks.computeIfAbsent(username, k -> new ConcurrentHashMap<>()).put(id, task);
        return task;
    }

    // ✅ Update user’s own task
    public Task updateTask(String username, Long id, Task taskUpdate) {
        Task existingTask = getTaskById(username, id);

        if (taskUpdate.getTitle() != null) {
            existingTask.setTitle(taskUpdate.getTitle());
        }
        if (taskUpdate.getDescription() != null) {
            existingTask.setDescription(taskUpdate.getDescription());
        }
        if (taskUpdate.getDueDate() != null) {
            LocalDate todayIST = LocalDate.now(IST_ZONE);
            if (taskUpdate.getDueDate().isBefore(todayIST)) {
                throw new IllegalArgumentException("Due date cannot be in the past. Current date (IST): " + todayIST);
            }
            existingTask.setDueDate(taskUpdate.getDueDate());
        }
        if (taskUpdate.getStatus() != null) {
            existingTask.setStatus(taskUpdate.getStatus());
        }

        existingTask.setUpdatedAt(LocalDateTime.now());
        userTasks.get(username).put(id, existingTask);
        return existingTask;
    }

    // ✅ Delete task for user
    public void deleteTask(String username, Long id) {
        Map<Long, Task> tasks = userTasks.get(username);
        if (tasks == null || tasks.remove(id) == null) {
            throw new TaskNotFoundException("Task with ID " + id + " not found for user " + username);
        }
    }

    // ✅ Mark task as complete
    public Task markAsComplete(String username, Long id) {
        Task task = getTaskById(username, id);
        task.setStatus(Task.TaskStatus.COMPLETED);
        task.setUpdatedAt(LocalDateTime.now());
        userTasks.get(username).put(id, task);
        return task;
    }

    // ✅ Filter by status for a user
    public List<Task> getTasksByStatus(String username, Task.TaskStatus status) {
        return getAllTasks(username).stream()
                .filter(task -> task.getStatus() == status)
                .collect(Collectors.toList());
    }

    // ✅ Filter due-today for a user
    public List<Task> getTasksDueToday(String username) {
        LocalDate todayIST = LocalDate.now(IST_ZONE);
        return getAllTasks(username).stream()
                .filter(task -> task.getDueDate() != null && task.getDueDate().equals(todayIST))
                .filter(task -> task.getStatus() == Task.TaskStatus.PENDING || task.getStatus() == Task.TaskStatus.IN_PROGRESS)
                .collect(Collectors.toList());
    }

    public LocalDate getCurrentDateIST() {
        return LocalDate.now(IST_ZONE);
    }

    // ✅ For testing - clear all user tasks
    void clearAllTasks() {
        userTasks.clear();
        idGenerator.set(1);
    }
}
