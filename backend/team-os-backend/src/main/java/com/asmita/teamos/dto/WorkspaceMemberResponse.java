
package com.asmita.teamos.dto;

import java.time.LocalDateTime;

public class WorkspaceMemberResponse {

    private Long id;
    private Long userId;
    private String fullName;
    private String email;
    private String role;
    private LocalDateTime joinedAt;

    public WorkspaceMemberResponse() {
    }

    public WorkspaceMemberResponse(
            Long id,
            Long userId,
            String fullName,
            String email,
            String role,
            LocalDateTime joinedAt) {

        this.id = id;
        this.userId = userId;
        this.fullName = fullName;
        this.email = email;
        this.role = role;
        this.joinedAt = joinedAt;
    }

    public Long getId() {
        return id;
    }

    public Long getUserId() {
        return userId;
    }

    public String getFullName() {
        return fullName;
    }

    public String getEmail() {
        return email;
    }

    public String getRole() {
        return role;
    }

    public LocalDateTime getJoinedAt() {
        return joinedAt;
    }
}
