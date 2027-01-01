
package com.asmita.teamos.service;

import java.util.List;
import java.util.Set;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.asmita.teamos.dto.TaskRequest;
import com.asmita.teamos.dto.TaskUpdateRequest;
import com.asmita.teamos.dto.TaskResponse;
import com.asmita.teamos.entity.Activity;
import com.asmita.teamos.entity.Task;
import com.asmita.teamos.entity.User;
import com.asmita.teamos.entity.Workspace;
import com.asmita.teamos.entity.WorkspaceMember;
import com.asmita.teamos.repository.ActivityRepository;
import com.asmita.teamos.repository.TaskRepository;
import com.asmita.teamos.repository.UserRepository;
import com.asmita.teamos.repository.WorkspaceRepository;
import com.asmita.teamos.repository.WorkspaceMemberRepository;

@Service
public class TaskService {

    private final TaskRepository taskRepository;
    private final WorkspaceRepository workspaceRepository;
    private final UserRepository userRepository;
    private final WorkspaceMemberRepository workspaceMemberRepository;
    private final ActivityRepository activityRepository;

    private static final Set<String> VALID_STATUSES =
            Set.of("TODO", "IN_PROGRESS", "COMPLETED");

    private static final Set<String> VALID_PRIORITIES =
            Set.of("LOW", "MEDIUM", "HIGH");

    public TaskService(
            TaskRepository taskRepository,
            WorkspaceRepository workspaceRepository,
            UserRepository userRepository,
            WorkspaceMemberRepository workspaceMemberRepository,
            ActivityRepository activityRepository) {

        this.taskRepository = taskRepository;
        this.workspaceRepository = workspaceRepository;
        this.userRepository = userRepository;
        this.workspaceMemberRepository = workspaceMemberRepository;
        this.activityRepository = activityRepository;
    }

    // CREATE TASK
    @Transactional
    public TaskResponse createTask(
            String requesterEmail,
            Long workspaceId,
            TaskRequest request) {

        if (request == null) {
            throw badRequest("Task request cannot be empty");
        }

        if (request.getTitle() == null || request.getTitle().isBlank()) {
            throw badRequest("Task title is required");
        }

        User requester = getUser(requesterEmail);
        Workspace workspace = getWorkspace(workspaceId);

        if (!isOwner(workspace, requester)
                && !isAdmin(workspaceId, requester)) {

            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Only workspace owner or admin can create tasks");
        }

        String priority = normalizePriority(request.getPriority());

        Task task = new Task();

        task.setTitle(request.getTitle().trim());
        task.setDescription(request.getDescription());
        task.setStatus("TODO");
        task.setPriority(priority);
        task.setDueDate(request.getDueDate());
        task.setWorkspace(workspace);
        task.setCreatedBy(requester);

        Task savedTask = taskRepository.save(task);

        saveActivity(
                "TASK_CREATED",
                requester.getFullName() + " created task: " + savedTask.getTitle(),
                workspace,
                requester
        );

        return mapToResponse(savedTask);
    }

    // UPDATE TASK DETAILS
    @Transactional
    public TaskResponse updateTask(
            String requesterEmail,
            Long workspaceId,
            Long taskId,
            TaskUpdateRequest request) {

        if (request == null) {
            throw badRequest("Task update request cannot be empty");
        }

        if (request.getTitle() == null || request.getTitle().isBlank()) {
            throw badRequest("Task title is required");
        }

        User requester = getUser(requesterEmail);
        Workspace workspace = getWorkspace(workspaceId);
        Task task = getTask(taskId, workspaceId);

        if (!isOwner(workspace, requester)
                && !isAdmin(workspaceId, requester)) {

            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Only workspace owner or admin can update tasks");
        }

        String priority = normalizePriority(request.getPriority());

        task.setTitle(request.getTitle().trim());
        task.setDescription(request.getDescription());
        task.setPriority(priority);
        task.setDueDate(request.getDueDate());

        Task savedTask = taskRepository.save(task);

        saveActivity(
                "TASK_UPDATED",
                requester.getFullName() + " updated task: " + savedTask.getTitle(),
                workspace,
                requester
        );

        return mapToResponse(savedTask);
    }

    // GET WORKSPACE TASKS
    public List<TaskResponse> getWorkspaceTasks(
            String requesterEmail,
            Long workspaceId) {

        User requester = getUser(requesterEmail);
        Workspace workspace = getWorkspace(workspaceId);

        checkWorkspaceAccess(workspace, workspaceId, requester);

        return taskRepository.findByWorkspaceId(workspaceId)
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    // GET PAGINATED WORKSPACE TASKS
    public Page<TaskResponse> getPaginatedWorkspaceTasks(
            String requesterEmail,
            Long workspaceId,
            int page,
            int size) {

        User requester = getUser(requesterEmail);
        Workspace workspace = getWorkspace(workspaceId);

        checkWorkspaceAccess(workspace, workspaceId, requester);

        if (page < 0 || size < 1 || size > 100) {
            throw badRequest(
                    "Page must be non-negative and size must be between 1 and 100");
        }

        return taskRepository
                .findByWorkspaceId(workspaceId, PageRequest.of(page, size))
                .map(this::mapToResponse);
    }

    // FILTER TASKS BY STATUS
    public List<TaskResponse> filterTasksByStatus(
            String requesterEmail,
            Long workspaceId,
            String status) {

        User requester = getUser(requesterEmail);
        Workspace workspace = getWorkspace(workspaceId);

        checkWorkspaceAccess(workspace, workspaceId, requester);

        if (status == null || status.isBlank()) {
            throw badRequest("Status cannot be empty");
        }

        String normalizedStatus = status.trim().toUpperCase();

        if (!VALID_STATUSES.contains(normalizedStatus)) {
            throw badRequest(
                    "Invalid status. Use TODO, IN_PROGRESS or COMPLETED");
        }

        return taskRepository
                .findByWorkspaceIdAndStatus(workspaceId, normalizedStatus)
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    // FILTER TASKS BY PRIORITY
    public List<TaskResponse> filterTasksByPriority(
            String requesterEmail,
            Long workspaceId,
            String priority) {

        User requester = getUser(requesterEmail);
        Workspace workspace = getWorkspace(workspaceId);

        checkWorkspaceAccess(workspace, workspaceId, requester);

        if (priority == null || priority.isBlank()) {
            throw badRequest("Priority cannot be empty");
        }

        String normalizedPriority = normalizePriority(priority);

        return taskRepository
                .findByWorkspaceIdAndPriority(workspaceId, normalizedPriority)
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    // SEARCH TASKS BY TITLE
    public List<TaskResponse> searchTasksByTitle(
            String requesterEmail,
            Long workspaceId,
            String title) {

        User requester = getUser(requesterEmail);
        Workspace workspace = getWorkspace(workspaceId);

        checkWorkspaceAccess(workspace, workspaceId, requester);

        if (title == null || title.isBlank()) {
            throw badRequest("Search title cannot be empty");
        }

        return taskRepository
                .findByWorkspaceIdAndTitleContainingIgnoreCase(
                        workspaceId, title.trim())
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    // GET MY ASSIGNED TASKS
    @Transactional(readOnly = true)
    public List<TaskResponse> getMyAssignedTasks(
            String requesterEmail) {

        User requester = getUser(requesterEmail);

        return taskRepository.findByAssignedToId(requester.getId())
                .stream()
                .filter(task ->
                        isOwner(task.getWorkspace(), requester)
                        || workspaceMemberRepository
                                .existsByWorkspaceIdAndUserId(
                                        task.getWorkspace().getId(),
                                        requester.getId()))
                .map(this::mapToResponse)
                .toList();
    }

    // ASSIGN TASK
    @Transactional
    public TaskResponse assignTask(
            String requesterEmail,
            Long workspaceId,
            Long taskId,
            Long userId) {

        if (userId == null) {
            throw badRequest("User ID is required");
        }

        User requester = getUser(requesterEmail);
        Workspace workspace = getWorkspace(workspaceId);
        Task task = getTask(taskId, workspaceId);

        if (!isOwner(workspace, requester)
                && !isAdmin(workspaceId, requester)) {

            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Only owner or admin can assign tasks");
        }

        User assignedUser = getUserById(userId);

        boolean isAssignedUserOwner =
                isOwner(workspace, assignedUser);

        boolean isAssignedUserMember =
                workspaceMemberRepository
                        .existsByWorkspaceIdAndUserId(workspaceId, userId);

        if (!isAssignedUserOwner && !isAssignedUserMember) {
            throw badRequest(
                    "Assigned user must belong to this workspace");
        }

        task.setAssignedTo(assignedUser);

        Task savedTask = taskRepository.save(task);

        saveActivity(
                "TASK_ASSIGNED",
                requester.getFullName() + " assigned task: "
                        + savedTask.getTitle() + " to "
                        + assignedUser.getFullName(),
                workspace,
                requester
        );

        return mapToResponse(savedTask);
    }

    // UPDATE TASK STATUS
    @Transactional
    public TaskResponse updateTaskStatus(
            String requesterEmail,
            Long workspaceId,
            Long taskId,
            String newStatus) {

        if (newStatus == null || newStatus.isBlank()) {
            throw badRequest("Status cannot be empty");
        }

        User requester = getUser(requesterEmail);
        Workspace workspace = getWorkspace(workspaceId);
        Task task = getTask(taskId, workspaceId);

        String status = newStatus.trim().toUpperCase();

        if (!VALID_STATUSES.contains(status)) {
            throw badRequest(
                    "Invalid status. Use TODO, IN_PROGRESS or COMPLETED");
        }

        boolean isOwnerUser = isOwner(workspace, requester);
        boolean isAdminUser = isAdmin(workspaceId, requester);

        boolean isAssignedMember =
                task.getAssignedTo() != null
                && task.getAssignedTo().getId().equals(requester.getId())
                && workspaceMemberRepository
                        .existsByWorkspaceIdAndUserId(
                                workspaceId, requester.getId());

        boolean isAuthorized =
                isOwnerUser || isAdminUser || isAssignedMember;

        if (!isAuthorized) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "You are not allowed to update this task");
        }

        String oldStatus = task.getStatus();

        task.setStatus(status);

        Task savedTask = taskRepository.save(task);

        if (!status.equals(oldStatus)) {
            saveActivity(
                    "TASK_STATUS_CHANGED",
                    requester.getFullName() + " changed status of task: "
                            + savedTask.getTitle() + " from "
                            + oldStatus + " to " + status,
                    workspace,
                    requester
            );
        }

        return mapToResponse(savedTask);
    }

    // DELETE TASK
    @Transactional
    public void deleteTask(
            String requesterEmail,
            Long workspaceId,
            Long taskId) {

        User requester = getUser(requesterEmail);
        Workspace workspace = getWorkspace(workspaceId);
        Task task = getTask(taskId, workspaceId);

        if (!isOwner(workspace, requester)
                && !isAdmin(workspaceId, requester)) {

            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Only workspace owner or admin can delete tasks");
        }

        String taskTitle = task.getTitle();

        saveActivity(
                "TASK_DELETED",
                requester.getFullName() + " deleted task: " + taskTitle,
                workspace,
                requester
        );

        taskRepository.delete(task);
    }

    // SAVE ACTIVITY
    private void saveActivity(
            String action,
            String description,
            Workspace workspace,
            User performedBy) {

        Activity activity = new Activity();

        activity.setAction(action);
        activity.setDescription(description);
        activity.setWorkspace(workspace);
        activity.setPerformedBy(performedBy);

        activityRepository.save(activity);
    }

    // CHECK WORKSPACE ACCESS
    private void checkWorkspaceAccess(
            Workspace workspace,
            Long workspaceId,
            User requester) {

        boolean isMember =
                workspaceMemberRepository
                        .existsByWorkspaceIdAndUserId(
                                workspaceId, requester.getId());

        if (!isOwner(workspace, requester) && !isMember) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "You are not a member of this workspace");
        }
    }

    // NORMALIZE AND VALIDATE PRIORITY
    private String normalizePriority(String priority) {

        String normalizedPriority =
                priority == null ? "MEDIUM" : priority.trim().toUpperCase();

        if (!VALID_PRIORITIES.contains(normalizedPriority)) {
            throw badRequest(
                    "Invalid priority. Use LOW, MEDIUM or HIGH");
        }

        return normalizedPriority;
    }

    // COMMON BAD REQUEST EXCEPTION
    private ResponseStatusException badRequest(String message) {
        return new ResponseStatusException(
                HttpStatus.BAD_REQUEST, message);
    }

    // FIND USER BY EMAIL
    private User getUser(String email) {

        User user = userRepository.findByEmail(email);

        if (user == null) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "User not found");
        }

        return user;
    }

    // FIND USER BY ID
    private User getUserById(Long userId) {

        return userRepository.findById(userId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Assigned user not found"));
    }

    // FIND WORKSPACE
    private Workspace getWorkspace(Long workspaceId) {

        return workspaceRepository.findById(workspaceId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Workspace not found"));
    }

    // FIND TASK
    private Task getTask(Long taskId, Long workspaceId) {

        return taskRepository.findByIdAndWorkspaceId(taskId, workspaceId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Task not found"));
    }

    // CHECK OWNER
    private boolean isOwner(Workspace workspace, User user) {

        return workspace.getOwner().getId().equals(user.getId());
    }

    // CHECK ADMIN
    private boolean isAdmin(Long workspaceId, User user) {

        WorkspaceMember member =
                workspaceMemberRepository
                        .findByWorkspaceIdAndUserId(
                                workspaceId, user.getId())
                        .orElse(null);

        return member != null && "ADMIN".equals(member.getRole());
    }

    // ENTITY TO RESPONSE DTO
    private TaskResponse mapToResponse(Task task) {

        User assignedUser = task.getAssignedTo();
        User creator = task.getCreatedBy();

        return new TaskResponse(
                task.getId(),
                task.getTitle(),
                task.getDescription(),
                task.getStatus(),
                task.getPriority(),
                task.getDueDate(),
                task.getWorkspace().getId(),
                assignedUser != null ? assignedUser.getId() : null,
                assignedUser != null ? assignedUser.getFullName() : null,
                creator.getId(),
                creator.getFullName(),
                task.getCreatedAt(),
                task.getUpdatedAt()
        );
    }
}
