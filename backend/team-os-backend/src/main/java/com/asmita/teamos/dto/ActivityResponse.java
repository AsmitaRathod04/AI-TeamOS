package com.asmita.teamos.dto;

import java.time.LocalDateTime;

public class ActivityResponse {

    private Long id;
    private String action;
    private String description;
    private String performedBy;
    private LocalDateTime createdAt;

    public ActivityResponse() {
    }

    public ActivityResponse(Long id, String action, String description,
                            String performedBy, LocalDateTime createdAt) {
        this.id = id;
        this.action = action;
        this.description = description;
        this.performedBy = performedBy;
        this.createdAt = createdAt;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getAction() {
        return action;
    }

    public void setAction(String action) {
        this.action = action;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getPerformedBy() {
        return performedBy;
    }

    public void setPerformedBy(String performedBy) {
        this.performedBy = performedBy;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
}