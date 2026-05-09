package com.example.demo.controller;

import com.example.demo.domain.Task;
import com.example.demo.service.AiTaskSuggestionService;
import com.example.demo.service.TaskService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/tasks")
public class TaskController {

    private final TaskService taskService;
    private final AiTaskSuggestionService aiTaskSuggestionService;

    public TaskController(TaskService taskService, AiTaskSuggestionService aiTaskSuggestionService) {
        this.taskService = taskService;
        this.aiTaskSuggestionService = aiTaskSuggestionService;
    }
    @PostMapping
    public ResponseEntity<Task> createTask(@Valid @RequestBody Task task) {
        Task createdTask = taskService.createTask(task);
        return new ResponseEntity<>(createdTask, HttpStatus.CREATED);
    }

    @PutMapping("/{id}")
    public ResponseEntity<Task> updateTask(@PathVariable Long id, @Valid @RequestBody Task task) {
        Task updatedTask = taskService.updateTask(id, task);
        return ResponseEntity.ok(updatedTask);
    }

    @GetMapping
    public ResponseEntity<List<Task>> getAllTasks() {
        List<Task> tasks = taskService.getAllTasks();
        return ResponseEntity.ok(tasks);
    }

    @GetMapping("/{id}")
    public ResponseEntity<Task> getTaskById(@PathVariable Long id) {
        Task task = taskService.getTaskById(id);
        return ResponseEntity.ok(task);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteTask(@PathVariable Long id) {
        taskService.deleteTask(id);
        return ResponseEntity.noContent().build();
    }

    // --- New AI Suggestion Endpoint ---

    @PostMapping("/suggest")
    public ResponseEntity<Task> suggestTask(@RequestBody SuggestionRequest request) {
        // We solely return the suggested task; it is up to the client to confirm it and call POST /api/tasks
        Task suggestedTask = aiTaskSuggestionService.suggestTaskFromText(request.rawText());
        return ResponseEntity.ok(suggestedTask);
    }

    // Small DTO to cleanly accept the string via standard application/json requests
    public record SuggestionRequest(String rawText) {}
}
