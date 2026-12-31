
package com.asmita.teamos.service;

import java.util.ArrayList;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.asmita.teamos.dto.WorkspaceMemberRequest;
import com.asmita.teamos.dto.WorkspaceMemberResponse;
import com.asmita.teamos.dto.WorkspaceMemberRoleRequest;
import com.asmita.teamos.entity.User;
import com.asmita.teamos.entity.Workspace;
import com.asmita.teamos.entity.WorkspaceMember;
import com.asmita.teamos.repository.UserRepository;
import com.asmita.teamos.repository.WorkspaceRepository;
import com.asmita.teamos.repository.WorkspaceMemberRepository;

@Service
public class WorkspaceMemberService {

    private final WorkspaceMemberRepository memberRepository;
    private final WorkspaceRepository workspaceRepository;
    private final UserRepository userRepository;

    public WorkspaceMemberService(
            WorkspaceMemberRepository memberRepository,
            WorkspaceRepository workspaceRepository,
            UserRepository userRepository) {

        this.memberRepository = memberRepository;
        this.workspaceRepository = workspaceRepository;
        this.userRepository = userRepository;
    }
      
    @Transactional
    public WorkspaceMemberResponse addMember(
            String requesterEmail,
            Long workspaceId,
            WorkspaceMemberRequest request) {

        User requester = userRepository.findByEmail(requesterEmail);

        if (requester == null) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND, "User not found");
        }

        Workspace workspace = workspaceRepository.findById(workspaceId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Workspace not found"));

        boolean isOwner = workspace.getOwner().getId()
                .equals(requester.getId());

        WorkspaceMember requesterMembership =
                memberRepository.findByWorkspaceIdAndUserId(
                        workspaceId, requester.getId())
                .orElse(null);

        boolean isAdmin = requesterMembership != null
                && "ADMIN".equals(requesterMembership.getRole());

        if (!isOwner && !isAdmin) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Only workspace owner or admin can add members");
        }

        if (request.getRole() == null) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Role is required");
        }

        String role = request.getRole().trim().toUpperCase();

        if (!role.equals("ADMIN") && !role.equals("MEMBER")) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Role must be ADMIN or MEMBER");
        }

        if (role.equals("ADMIN") && !isOwner) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Only workspace owner can assign ADMIN role");
        }

        User newUser = userRepository.findByEmail(request.getEmail());

        if (newUser == null) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "User with this email does not exist");
        }

        if (workspace.getOwner().getId().equals(newUser.getId())) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Workspace owner is already the owner");
        }

        if (memberRepository.existsByWorkspaceIdAndUserId(
                workspaceId, newUser.getId())) {

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "User is already a workspace member");
        }

        WorkspaceMember member = new WorkspaceMember();
        member.setWorkspace(workspace);
        member.setUser(newUser);
        member.setRole(role);

        WorkspaceMember savedMember = memberRepository.save(member);

        return new WorkspaceMemberResponse(
                savedMember.getId(),
                newUser.getId(),
                newUser.getFullName(),
                newUser.getEmail(),
                savedMember.getRole(),
                savedMember.getJoinedAt()
        );
    }

    public List<WorkspaceMemberResponse> getMembers(
            String requesterEmail,
            Long workspaceId) {

        User requester = userRepository.findByEmail(requesterEmail);

        if (requester == null) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND, "User not found");
        }

        Workspace workspace = workspaceRepository.findById(workspaceId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Workspace not found"));

        boolean isOwner = workspace.getOwner().getId()
                .equals(requester.getId());

        boolean isMember = memberRepository.existsByWorkspaceIdAndUserId(
                workspaceId, requester.getId());

        if (!isOwner && !isMember) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "You are not a member of this workspace");
        }

        List<WorkspaceMemberResponse> responses = new ArrayList<>();

        User owner = workspace.getOwner();

        responses.add(new WorkspaceMemberResponse(
                null,
                owner.getId(),
                owner.getFullName(),
                owner.getEmail(),
                "OWNER",
                workspace.getCreatedAt()
        ));

        List<WorkspaceMember> members =
                memberRepository.findByWorkspaceId(workspaceId);

        for (WorkspaceMember member : members) {

            User user = member.getUser();

            responses.add(new WorkspaceMemberResponse(
                    member.getId(),
                    user.getId(),
                    user.getFullName(),
                    user.getEmail(),
                    member.getRole(),
                    member.getJoinedAt()
            ));
        }

        return responses;
    }

    @Transactional
    public void removeMember(
            String requesterEmail,
            Long workspaceId,
            Long memberUserId) {

        User requester = userRepository.findByEmail(requesterEmail);

        if (requester == null) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND, "User not found");
        }

        Workspace workspace = workspaceRepository.findById(workspaceId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Workspace not found"));

        boolean isOwner = workspace.getOwner().getId()
                .equals(requester.getId());

        WorkspaceMember requesterMembership =
                memberRepository.findByWorkspaceIdAndUserId(
                        workspaceId, requester.getId())
                .orElse(null);

        boolean isAdmin = requesterMembership != null
                && "ADMIN".equals(requesterMembership.getRole());

        if (!isOwner && !isAdmin) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Only owner or admin can remove members");
        }

        if (workspace.getOwner().getId().equals(memberUserId)) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Workspace owner cannot be removed");
        }

        WorkspaceMember targetMember =
                memberRepository.findByWorkspaceIdAndUserId(
                        workspaceId, memberUserId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Workspace member not found"));

        if (isAdmin && !isOwner
                && !"MEMBER".equals(targetMember.getRole())) {

            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Admin can only remove regular members");
        }

        memberRepository.deleteByWorkspaceIdAndUserId(
                workspaceId, memberUserId);
    }

    @Transactional
    public WorkspaceMemberResponse updateMemberRole(
            String requesterEmail,
            Long workspaceId,
            Long memberUserId,
            WorkspaceMemberRoleRequest request) {

        User requester = userRepository.findByEmail(requesterEmail);

        if (requester == null) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND, "User not found");
        }

        Workspace workspace = workspaceRepository.findById(workspaceId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Workspace not found"));

        boolean isOwner = workspace.getOwner().getId()
                .equals(requester.getId());

        if (!isOwner) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Only workspace owner can update member roles");
        }

        if (workspace.getOwner().getId().equals(memberUserId)) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Workspace owner's role cannot be changed");
        }

        if (request.getRole() == null) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Role is required");
        }

        String newRole = request.getRole().trim().toUpperCase();

        if (!newRole.equals("ADMIN") && !newRole.equals("MEMBER")) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Role must be ADMIN or MEMBER");
        }

        WorkspaceMember member =
                memberRepository.findByWorkspaceIdAndUserId(
                        workspaceId, memberUserId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Workspace member not found"));

        member.setRole(newRole);

        WorkspaceMember updatedMember = memberRepository.save(member);

        User user = updatedMember.getUser();

        return new WorkspaceMemberResponse(
                updatedMember.getId(),
                user.getId(),
                user.getFullName(),
                user.getEmail(),
                updatedMember.getRole(),
                updatedMember.getJoinedAt()
        );
    }
}
