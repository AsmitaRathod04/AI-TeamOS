
package com.asmita.teamos.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.asmita.teamos.entity.WorkspaceMember;

public interface WorkspaceMemberRepository
        extends JpaRepository<WorkspaceMember, Long> {

    List<WorkspaceMember> findByWorkspaceId(Long workspaceId);

    Optional<WorkspaceMember> findByWorkspaceIdAndUserId(
            Long workspaceId,
            Long userId
    );

    boolean existsByWorkspaceIdAndUserId(
            Long workspaceId,
            Long userId
    );

    void deleteByWorkspaceIdAndUserId(
            Long workspaceId,
            Long userId
    );
}
