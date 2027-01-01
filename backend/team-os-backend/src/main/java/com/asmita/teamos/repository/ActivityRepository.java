package com.asmita.teamos.repository;

import com.asmita.teamos.entity.Activity;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface ActivityRepository extends JpaRepository<Activity, Long> {

    List<Activity> findByWorkspaceIdOrderByCreatedAtDesc(Long workspaceId);
}