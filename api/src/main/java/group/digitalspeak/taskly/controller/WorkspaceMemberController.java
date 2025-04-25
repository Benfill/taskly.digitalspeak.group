package group.digitalspeak.taskly.controller;

import java.util.List;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import group.digitalspeak.taskly.model.entity.WorkspaceMember;
import group.digitalspeak.taskly.model.entity.enums.WorkspaceRole;
import group.digitalspeak.taskly.service.IWorkspaceMemberService;

@RestController
@RequestMapping("/api/workspace-members")
@Validated
public class WorkspaceMemberController {

    private final IWorkspaceMemberService memberService;

    @Autowired
    public WorkspaceMemberController(IWorkspaceMemberService memberService) {
        this.memberService = memberService;
    }

    @GetMapping("/workspace/{workspaceId}")
    public ResponseEntity<List<WorkspaceMember>> getAllMembersOfWorkspace(@PathVariable UUID workspaceId) {
        List<WorkspaceMember> members = memberService.getAllMembersOfWorkspace(workspaceId);
        return ResponseEntity.ok(members);
    }

    @PostMapping("/workspace/{workspaceId}/user/{userId}")
    public ResponseEntity<WorkspaceMember> addMemberToWorkspace(
            @PathVariable UUID workspaceId,
            @PathVariable UUID userId,
            @RequestParam WorkspaceRole role) {
        WorkspaceMember member = memberService.addMemberToWorkspace(workspaceId, userId, role);
        return new ResponseEntity<>(member, HttpStatus.CREATED);
    }

    @DeleteMapping("/workspace/{workspaceId}/user/{userId}")
    public ResponseEntity<Void> removeMemberFromWorkspace(
            @PathVariable UUID workspaceId,
            @PathVariable UUID userId) {
        memberService.removeMemberFromWorkspace(workspaceId, userId);
        return ResponseEntity.noContent().build();
    }

    @PutMapping("/workspace/{workspaceId}/user/{userId}/role")
    public ResponseEntity<WorkspaceMember> updateMemberRole(
            @PathVariable UUID workspaceId,
            @PathVariable UUID userId,
            @RequestParam WorkspaceRole newRole) {
        WorkspaceMember member = memberService.updateMemberRole(workspaceId, userId, newRole);
        return ResponseEntity.ok(member);
    }

    @GetMapping("/workspace/{workspaceId}/user/{userId}/is-admin")
    public ResponseEntity<Boolean> isUserWorkspaceAdmin(
            @PathVariable UUID workspaceId,
            @PathVariable UUID userId) {
        boolean isAdmin = memberService.isUserWorkspaceAdmin(workspaceId, userId);
        return ResponseEntity.ok(isAdmin);
    }
} 