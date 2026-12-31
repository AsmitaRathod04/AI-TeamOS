
package com.asmita.teamos.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;

import com.asmita.teamos.dto.WorkspaceMemberRequest;
import com.asmita.teamos.dto.WorkspaceMemberResponse;
import com.asmita.teamos.dto.WorkspaceMemberRoleRequest;
import com.asmita.teamos.service.WorkspaceMemberService;

@RestController
@RequestMapping("/api/workspaces/{workspaceId}/members")
public class WorkspaceMemberController {

    private final WorkspaceMemberService memberService;

    public WorkspaceMemberController(
            WorkspaceMemberService memberService) {

        this.memberService = memberService;
    }

    @PostMapping
    public ResponseEntity<WorkspaceMemberResponse> addMember(
            @PathVariable Long workspaceId,
            @Valid @RequestBody WorkspaceMemberRequest request) {

        String email = SecurityContextHolder
                .getContext()
                .getAuthentication()
                .getName();

        WorkspaceMemberResponse response =
                memberService.addMember(email, workspaceId, request);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(response);
    }

    @GetMapping
    public ResponseEntity<List<WorkspaceMemberResponse>> getMembers(
            @PathVariable Long workspaceId) {

        String email = SecurityContextHolder
                .getContext()
                .getAuthentication()
                .getName();

        List<WorkspaceMemberResponse> members =
                memberService.getMembers(email, workspaceId);

        return ResponseEntity.ok(members);
    }

    @DeleteMapping("/{userId}")
    public ResponseEntity<String> removeMember(
            @PathVariable Long workspaceId,
            @PathVariable Long userId) {

        String email = SecurityContextHolder
                .getContext()
                .getAuthentication()
                .getName();

        memberService.removeMember(email, workspaceId, userId);

        return ResponseEntity.ok(
                "Workspace member removed successfully!"
        );
    }

    @PutMapping("/{userId}/role")
    public ResponseEntity<WorkspaceMemberResponse> updateMemberRole(
            @PathVariable Long workspaceId,
            @PathVariable Long userId,
            @Valid @RequestBody WorkspaceMemberRoleRequest request) {

        String email = SecurityContextHolder
                .getContext()
                .getAuthentication()
                .getName();

        WorkspaceMemberResponse response =
                memberService.updateMemberRole(
                        email, workspaceId, userId, request);

        return ResponseEntity.ok(response);
    }
}
