
package com.asmita.teamos.dto;

import java.time.LocalDateTime;

public class WorkspaceResponse {

    private Long id;
    private String name;
    private String description;
    private Long ownerId;
    private String ownerName;
    private LocalDateTime createdAt;

    public WorkspaceResponse() {
    }

    public WorkspaceResponse(
            Long id,
            String name,
            String description,
            Long ownerId,
            String ownerName,
            LocalDateTime createdAt) {

        this.id = id;
        this.name = name;
        this.description = description;
        this.ownerId = ownerId;
        this.ownerName = ownerName;
        this.createdAt = createdAt;
    }

    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getDescription() {
        return description;
    }

    public Long getOwnerId() {
        return ownerId;
    }

    public String getOwnerName() {
        return ownerName;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
}
