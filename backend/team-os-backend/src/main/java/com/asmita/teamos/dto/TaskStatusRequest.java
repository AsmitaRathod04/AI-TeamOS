package com.asmita.teamos.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

public class TaskStatusRequest {

    @NotBlank(message = "Task status is required")
    @Pattern(
        regexp = "^(TODO|IN_PROGRESS|COMPLETED)$",
        message = "Status must be TODO, IN_PROGRESS, or COMPLETED"
    )
    private String status;

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }
}