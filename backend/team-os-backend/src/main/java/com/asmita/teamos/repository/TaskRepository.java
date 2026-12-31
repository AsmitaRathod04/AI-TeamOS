
package com.asmita.teamos.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import com.asmita.teamos.entity.Task;

public interface TaskRepository extends JpaRepository<Task, Long> {

    List<Task> findByWorkspaceId(Long workspaceId);

    List<Task> findByAssignedToId(Long userId);

    Optional<Task> findByIdAndWorkspaceId(Long taskId, Long workspaceId);

    List<Task> findByWorkspaceIdAndStatus(Long workspaceId, String status);

    List<Task> findByWorkspaceIdAndPriority(Long workspaceId, String priority);

    List<Task> findByWorkspaceIdAndTitleContainingIgnoreCase(
            Long workspaceId, String title);

    // PAGINATION
    Page<Task> findByWorkspaceId(Long workspaceId, Pageable pageable);
}
