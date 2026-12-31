
package com.asmita.teamos.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;

import com.asmita.teamos.dto.WorkspaceRequest;
import com.asmita.teamos.dto.WorkspaceResponse;
import com.asmita.teamos.service.WorkspaceService;

@RestController
@RequestMapping("/api/workspaces")
public class WorkspaceController {

    private final WorkspaceService workspaceService;

    public WorkspaceController(WorkspaceService workspaceService) {
        this.workspaceService = workspaceService;
    }

    @PostMapping
    public ResponseEntity<WorkspaceResponse> createWorkspace(
            @Valid @RequestBody WorkspaceRequest request) {

        String email = SecurityContextHolder
                .getContext()
                .getAuthentication()
                .getName();

        WorkspaceResponse response =
                workspaceService.createWorkspace(email, request);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(response);
    }

    @GetMapping("/my")
    public ResponseEntity<List<WorkspaceResponse>> getMyWorkspaces() {

        String email = SecurityContextHolder
                .getContext()
                .getAuthentication()
                .getName();

        List<WorkspaceResponse> workspaces =
                workspaceService.getMyWorkspaces(email);

        return ResponseEntity.ok(workspaces);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<String> deleteWorkspace(
            @PathVariable Long id) {

        String email = SecurityContextHolder
                .getContext()
                .getAuthentication()
                .getName();

        

        workspaceService.deleteWorkspace(email, id);

        return ResponseEntity.ok("Workspace deleted successfully!");
    }

    @PutMapping("/{id}")
    public ResponseEntity<WorkspaceResponse> updateWorkspace(
            @PathVariable Long id,
            @Valid @RequestBody WorkspaceRequest request) {

        String email = SecurityContextHolder
                .getContext()
                .getAuthentication()
                .getName();

        

        WorkspaceResponse response =
                workspaceService.updateWorkspace(email, id, request);

        return ResponseEntity.ok(response);
    }
}
