package com.asmita.teamos.controller;

import com.asmita.teamos.dto.ActivityResponse;
import com.asmita.teamos.service.ActivityService;

import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/workspaces/{workspaceId}/activities")
public class ActivityController {

    private final ActivityService activityService;

    public ActivityController(ActivityService activityService) {
        this.activityService = activityService;
    }

    @GetMapping
    public List<ActivityResponse> getWorkspaceActivities(
            @PathVariable Long workspaceId) {

        return activityService.getWorkspaceActivities(workspaceId);
    }
}