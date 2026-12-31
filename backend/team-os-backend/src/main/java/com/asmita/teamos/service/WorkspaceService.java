
package com.asmita.teamos.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import com.asmita.teamos.dto.WorkspaceRequest;
import com.asmita.teamos.dto.WorkspaceResponse;
import com.asmita.teamos.entity.User;
import com.asmita.teamos.entity.Workspace;
import com.asmita.teamos.repository.UserRepository;
import com.asmita.teamos.repository.WorkspaceRepository;

@Service
public class WorkspaceService {

    private final WorkspaceRepository workspaceRepository;
    private final UserRepository userRepository;

    public WorkspaceService(
            WorkspaceRepository workspaceRepository,
            UserRepository userRepository) {

        this.workspaceRepository = workspaceRepository;
        this.userRepository = userRepository;
    }

    public WorkspaceResponse createWorkspace(
            String email,
            WorkspaceRequest request) {

        User owner = userRepository.findByEmail(email);

        if (owner == null) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "User not found"
            );
        }

        Workspace workspace = new Workspace();
        workspace.setName(request.getName());
        workspace.setDescription(request.getDescription());
        workspace.setOwner(owner);

        Workspace savedWorkspace = workspaceRepository.save(workspace);

        return new WorkspaceResponse(
                savedWorkspace.getId(),
                savedWorkspace.getName(),
                savedWorkspace.getDescription(),
                owner.getId(),
                owner.getFullName(),
                savedWorkspace.getCreatedAt()
        );
    }

    public List<WorkspaceResponse> getMyWorkspaces(String email) {

        User owner = userRepository.findByEmail(email);

        if (owner == null) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "User not found"
            );
        }

        List<Workspace> workspaces =
                workspaceRepository.findByOwnerId(owner.getId());

        return workspaces.stream()
                .map(workspace -> new WorkspaceResponse(
                        workspace.getId(),
                        workspace.getName(),
                        workspace.getDescription(),
                        owner.getId(),
                        owner.getFullName(),
                        workspace.getCreatedAt()
                ))
                .toList();
    }

    public void deleteWorkspace(String email, Long workspaceId) {

        User owner = userRepository.findByEmail(email);

        if (owner == null) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "User not found"
            );
        }

        Workspace workspace = workspaceRepository
                .findByIdAndOwnerId(workspaceId, owner.getId())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Workspace not found"
                ));

        workspaceRepository.delete(workspace);
    }

    // Update workspace securely
    public WorkspaceResponse updateWorkspace(
            String email,
            Long workspaceId,
            WorkspaceRequest request) {

        User owner = userRepository.findByEmail(email);

        if (owner == null) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "User not found"
            );
        }

        Workspace workspace = workspaceRepository
                .findByIdAndOwnerId(workspaceId, owner.getId())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Workspace not found"
                ));

        workspace.setName(request.getName());
        workspace.setDescription(request.getDescription());

        Workspace updatedWorkspace = workspaceRepository.save(workspace);

        return new WorkspaceResponse(
                updatedWorkspace.getId(),
                updatedWorkspace.getName(),
                updatedWorkspace.getDescription(),
                owner.getId(),
                owner.getFullName(),
                updatedWorkspace.getCreatedAt()
        );
    }
}
