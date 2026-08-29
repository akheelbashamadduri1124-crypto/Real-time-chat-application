package com.chatapp.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.chatapp.entity.ChatGroup;
import com.chatapp.entity.GroupMember;
import com.chatapp.service.GroupService;

@RestController
@RequestMapping("/api/groups")
public class GroupController {

    private final GroupService groupService;

    public GroupController(GroupService groupService) {
        this.groupService = groupService;
    }

    @PostMapping
    public ResponseEntity<ChatGroup> createGroup(
            @RequestParam String name,
            @RequestParam Long createdByUserId,
            @RequestParam(required = false) String groupImage) {

        ChatGroup group = groupService.createGroup(
                name,
                createdByUserId,
                groupImage
        );

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(group);
    }

    @GetMapping
    public ResponseEntity<List<ChatGroup>> getAllGroups() {
        return ResponseEntity.ok(groupService.getAllGroups());
    }

    @PostMapping("/{id}/members")
    public ResponseEntity<GroupMember> addMember(
            @PathVariable Long id,
            @RequestBody AddMemberRequest request) {

        GroupMember member = groupService.addMember(
                id,
                request.getUserId()
        );

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(member);
    }

    @GetMapping("/{id}/members")
    public ResponseEntity<List<GroupMember>> getGroupMembers(
            @PathVariable Long id) {

        return ResponseEntity.ok(
                groupService.getGroupMembers(id)
        );
    }

    public static class AddMemberRequest {

        private Long userId;

        public AddMemberRequest() {
        }

        public Long getUserId() {
            return userId;
        }

        public void setUserId(Long userId) {
            this.userId = userId;
        }
    }
}