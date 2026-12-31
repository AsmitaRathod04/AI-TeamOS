
package com.asmita.teamos.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.asmita.teamos.dto.TaskResponse;
import com.asmita.teamos.service.TaskService;

@RestController
@RequestMapping("/api/tasks")
public class MyTaskController {

    private final TaskService taskService;

    public MyTaskController(TaskService taskService) {
        this.taskService = taskService;
    }

    // GET MY ASSIGNED TASKS
    @GetMapping("/my-assigned")
    public ResponseEntity<List<TaskResponse>> getMyAssignedTasks() {

        String email = SecurityContextHolder
                .getContext()
                .getAuthentication()
                .getName();

        List<TaskResponse> tasks =
                taskService.getMyAssignedTasks(email);

        return ResponseEntity.ok(tasks);
    }
}
