
package com.asmita.teamos.controller;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.web.PagedModel;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;

import com.asmita.teamos.dto.TaskRequest;
import com.asmita.teamos.dto.TaskResponse;
import com.asmita.teamos.dto.TaskAssignRequest;
import com.asmita.teamos.dto.TaskStatusRequest;
import com.asmita.teamos.dto.TaskUpdateRequest;
import com.asmita.teamos.service.TaskService;

@RestController
@RequestMapping("/api/workspaces/{workspaceId}/tasks")
public class TaskController {

    private final TaskService taskService;

    public TaskController(TaskService taskService) {
        this.taskService = taskService;
    }

    // GET LOGGED-IN USER EMAIL
    private String getCurrentUserEmail() {
        return SecurityContextHolder
                .getContext()
                .getAuthentication()
                .getName();
    }

    // CREATE TASK
    @PostMapping
    public ResponseEntity<TaskResponse> createTask(
            @PathVariable Long workspaceId,
            @Valid @RequestBody TaskRequest request) {

        TaskResponse response = taskService.createTask(
                getCurrentUserEmail(),
                workspaceId,
                request
        );

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(response);
    }

    // GET ALL WORKSPACE TASKS
    @GetMapping
    public ResponseEntity<List<TaskResponse>> getWorkspaceTasks(
            @PathVariable Long workspaceId) {

        List<TaskResponse> tasks =
                taskService.getWorkspaceTasks(
                        getCurrentUserEmail(),
                        workspaceId
                );

        return ResponseEntity.ok(tasks);
    }

    // GET PAGINATED WORKSPACE TASKS
    @GetMapping("/page")
    public ResponseEntity<PagedModel<TaskResponse>> getPaginatedWorkspaceTasks(
            @PathVariable Long workspaceId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "5") int size) {

        Page<TaskResponse> tasks =
                taskService.getPaginatedWorkspaceTasks(
                        getCurrentUserEmail(),
                        workspaceId,
                        page,
                        size
                );

        return ResponseEntity.ok(new PagedModel<>(tasks));
    }

    // FILTER TASKS BY STATUS
    @GetMapping("/filter/status")
    public ResponseEntity<List<TaskResponse>> filterTasksByStatus(
            @PathVariable Long workspaceId,
            @RequestParam String status) {

        List<TaskResponse> tasks =
                taskService.filterTasksByStatus(
                        getCurrentUserEmail(),
                        workspaceId,
                        status
                );

        return ResponseEntity.ok(tasks);
    }

    // FILTER TASKS BY PRIORITY
    @GetMapping("/filter/priority")
    public ResponseEntity<List<TaskResponse>> filterTasksByPriority(
            @PathVariable Long workspaceId,
            @RequestParam String priority) {

        List<TaskResponse> tasks =
                taskService.filterTasksByPriority(
                        getCurrentUserEmail(),
                        workspaceId,
                        priority
                );

        return ResponseEntity.ok(tasks);
    }

    // SEARCH TASKS BY TITLE
    @GetMapping("/search")
    public ResponseEntity<List<TaskResponse>> searchTasksByTitle(
            @PathVariable Long workspaceId,
            @RequestParam String title) {

        List<TaskResponse> tasks =
                taskService.searchTasksByTitle(
                        getCurrentUserEmail(),
                        workspaceId,
                        title
                );

        return ResponseEntity.ok(tasks);
    }

    // UPDATE TASK DETAILS
    @PutMapping("/{taskId}")
    public ResponseEntity<TaskResponse> updateTask(
            @PathVariable Long workspaceId,
            @PathVariable Long taskId,
            @Valid @RequestBody TaskUpdateRequest request) {

        TaskResponse response = taskService.updateTask(
                getCurrentUserEmail(),
                workspaceId,
                taskId,
                request
        );

        return ResponseEntity.ok(response);
    }

    // ASSIGN TASK
    @PutMapping("/{taskId}/assign")
    public ResponseEntity<TaskResponse> assignTask(
            @PathVariable Long workspaceId,
            @PathVariable Long taskId,
            @Valid @RequestBody TaskAssignRequest request) {

        TaskResponse response = taskService.assignTask(
                getCurrentUserEmail(),
                workspaceId,
                taskId,
                request.getUserId()
        );

        return ResponseEntity.ok(response);
    }

    // UPDATE TASK STATUS
    @PutMapping("/{taskId}/status")
    public ResponseEntity<TaskResponse> updateTaskStatus(
            @PathVariable Long workspaceId,
            @PathVariable Long taskId,
            @Valid @RequestBody TaskStatusRequest request) {

        TaskResponse response = taskService.updateTaskStatus(
                getCurrentUserEmail(),
                workspaceId,
                taskId,
                request.getStatus()
        );

        return ResponseEntity.ok(response);
    }

    // DELETE TASK
    @DeleteMapping("/{taskId}")
    public ResponseEntity<Void> deleteTask(
            @PathVariable Long workspaceId,
            @PathVariable Long taskId) {

        taskService.deleteTask(
                getCurrentUserEmail(),
                workspaceId,
                taskId
        );

        return ResponseEntity.noContent().build();
    }
}
