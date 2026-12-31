
package com.asmita.teamos.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.asmita.teamos.entity.Workspace;

public interface WorkspaceRepository extends JpaRepository<Workspace, Long> {

    List<Workspace> findByOwnerId(Long ownerId);

    Optional<Workspace> findByIdAndOwnerId(Long id, Long ownerId);

}
