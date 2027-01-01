package com.asmita.teamos.service;

import com.asmita.teamos.dto.ActivityResponse;
import com.asmita.teamos.entity.Activity;
import com.asmita.teamos.repository.ActivityRepository;

import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class ActivityService {

    private final ActivityRepository activityRepository;

    public ActivityService(ActivityRepository activityRepository) {
        this.activityRepository = activityRepository;
    }

    public List<ActivityResponse> getWorkspaceActivities(Long workspaceId) {

        List<Activity> activities =
                activityRepository.findByWorkspaceIdOrderByCreatedAtDesc(workspaceId);

        return activities.stream()
                .map(activity -> new ActivityResponse(
                        activity.getId(),
                        activity.getAction(),
                        activity.getDescription(),
                        activity.getPerformedBy().getFullName(),
                        activity.getCreatedAt()
                ))
                .collect(Collectors.toList());
    }
}