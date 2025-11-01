package com.taskmanager.service;

import com.taskmanager.exception.TaskNotFoundException;
import com.taskmanager.model.Task;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
class TaskServiceTest {

    @Autowired
    private TaskService taskService;

    @BeforeEach
    void setUp() {
        // Clear all tasks before each test
        taskService.clearAllTasks();
    }

    @Test
    void testCreateTask() {
        // Given
        Task task = new Task();
        task.setTitle("Test Task");
        task.setDescription("Test Description");
        task.setDueDate(LocalDate.now().plusDays(1));
        task.setStatus(Task.TaskStatus.PENDING);

        // When
        Task createdTask = taskService.createTask(task);

        // Then
        assertNotNull(createdTask.getId());
        assertEquals("Test Task", createdTask.getTitle());
        assertEquals("Test Description", createdTask.getDescription());
        assertEquals(Task.TaskStatus.PENDING, createdTask.getStatus());
        assertNotNull(createdTask.getCreatedAt());
        assertNotNull(createdTask.getUpdatedAt());
    }

    @Test
    void testGetTaskById() {
        // Given
        Task task = new Task();
        task.setTitle("Test Task");
        task.setDescription("Test Description");
        task.setDueDate(LocalDate.now().plusDays(1));
        Task createdTask = taskService.createTask(task);
        Long taskId = createdTask.getId();

        // When
        Task retrievedTask = taskService.getTaskById(taskId);

        // Then
        assertNotNull(retrievedTask);
        assertEquals(taskId, retrievedTask.getId());
        assertEquals("Test Task", retrievedTask.getTitle());
    }

    @Test
    void testGetTaskByIdNotFound() {
        // Given
        Long nonExistentId = 999L;

        // When & Then
        assertThrows(TaskNotFoundException.class, () -> {
            taskService.getTaskById(nonExistentId);
        });
    }

    @Test
    void testGetAllTasks() {
        // Given
        Task task1 = new Task();
        task1.setTitle("Task 1");
        task1.setDueDate(LocalDate.now().plusDays(1));
        taskService.createTask(task1);

        Task task2 = new Task();
        task2.setTitle("Task 2");
        task2.setDueDate(LocalDate.now().plusDays(2));
        taskService.createTask(task2);

        // When
        List<Task> tasks = taskService.getAllTasks();

        // Then
        assertEquals(2, tasks.size());
    }

    @Test
    void testUpdateTask() {
        // Given
        Task task = new Task();
        task.setTitle("Original Title");
        task.setDescription("Original Description");
        task.setDueDate(LocalDate.now().plusDays(1));
        Task createdTask = taskService.createTask(task);
        Long taskId = createdTask.getId();

        // When
        Task updateTask = new Task();
        updateTask.setTitle("Updated Title");
        updateTask.setDescription("Updated Description");
        updateTask.setStatus(Task.TaskStatus.IN_PROGRESS);
        Task updatedTask = taskService.updateTask(taskId, updateTask);

        // Then
        assertEquals("Updated Title", updatedTask.getTitle());
        assertEquals("Updated Description", updatedTask.getDescription());
        assertEquals(Task.TaskStatus.IN_PROGRESS, updatedTask.getStatus());
        assertNotNull(updatedTask.getUpdatedAt());
    }

    @Test
    void testUpdateTaskNotFound() {
        // Given
        Long nonExistentId = 999L;
        Task updateTask = new Task();
        updateTask.setTitle("Updated Title");

        // When & Then
        assertThrows(TaskNotFoundException.class, () -> {
            taskService.updateTask(nonExistentId, updateTask);
        });
    }

    @Test
    void testDeleteTask() {
        // Given
        Task task = new Task();
        task.setTitle("Task to Delete");
        task.setDueDate(LocalDate.now().plusDays(1));
        Task createdTask = taskService.createTask(task);
        Long taskId = createdTask.getId();

        // When
        taskService.deleteTask(taskId);

        // Then
        assertThrows(TaskNotFoundException.class, () -> {
            taskService.getTaskById(taskId);
        });
    }

    @Test
    void testDeleteTaskNotFound() {
        // Given
        Long nonExistentId = 999L;

        // When & Then
        assertThrows(TaskNotFoundException.class, () -> {
            taskService.deleteTask(nonExistentId);
        });
    }

    @Test
    void testMarkAsComplete() {
        // Given
        Task task = new Task();
        task.setTitle("Task to Complete");
        task.setDueDate(LocalDate.now().plusDays(1));
        task.setStatus(Task.TaskStatus.PENDING);
        Task createdTask = taskService.createTask(task);
        Long taskId = createdTask.getId();

        // When
        Task completedTask = taskService.markAsComplete(taskId);

        // Then
        assertEquals(Task.TaskStatus.COMPLETED, completedTask.getStatus());
        assertNotNull(completedTask.getUpdatedAt());
    }

    @Test
    void testMarkAsCompleteNotFound() {
        // Given
        Long nonExistentId = 999L;

        // When & Then
        assertThrows(TaskNotFoundException.class, () -> {
            taskService.markAsComplete(nonExistentId);
        });
    }

    @Test
    void testGetTasksByStatus() {
        // Given
        Task task1 = new Task();
        task1.setTitle("Pending Task");
        task1.setDueDate(LocalDate.now().plusDays(1));
        task1.setStatus(Task.TaskStatus.PENDING);
        taskService.createTask(task1);

        Task task2 = new Task();
        task2.setTitle("Completed Task");
        task2.setDueDate(LocalDate.now().plusDays(2));
        task2.setStatus(Task.TaskStatus.COMPLETED);
        taskService.createTask(task2);

        Task task3 = new Task();
        task3.setTitle("Another Pending Task");
        task3.setDueDate(LocalDate.now().plusDays(3));
        task3.setStatus(Task.TaskStatus.PENDING);
        taskService.createTask(task3);

        // When
        List<Task> pendingTasks = taskService.getTasksByStatus(Task.TaskStatus.PENDING);
        List<Task> completedTasks = taskService.getTasksByStatus(Task.TaskStatus.COMPLETED);

        // Then
        assertEquals(2, pendingTasks.size());
        assertEquals(1, completedTasks.size());
        assertTrue(pendingTasks.stream().allMatch(t -> t.getStatus() == Task.TaskStatus.PENDING));
        assertTrue(completedTasks.stream().allMatch(t -> t.getStatus() == Task.TaskStatus.COMPLETED));
    }

    @Test
    void testTaskIdGeneration() {
        // Given & When
        Task task1 = taskService.createTask(createTestTask("Task 1"));
        Task task2 = taskService.createTask(createTestTask("Task 2"));
        Task task3 = taskService.createTask(createTestTask("Task 3"));

        // Then
        assertNotNull(task1.getId());
        assertNotNull(task2.getId());
        assertNotNull(task3.getId());
        assertNotEquals(task1.getId(), task2.getId());
        assertNotEquals(task2.getId(), task3.getId());
    }

    private Task createTestTask(String title) {
        Task task = new Task();
        task.setTitle(title);
        task.setDescription("Test Description");
        task.setDueDate(LocalDate.now().plusDays(1));
        task.setStatus(Task.TaskStatus.PENDING);
        return task;
    }
}

