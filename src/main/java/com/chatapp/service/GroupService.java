package com.chatapp.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.chatapp.entity.ChatGroup;
import com.chatapp.entity.GroupMember;
import com.chatapp.entity.User;
import com.chatapp.exception.UserNotFoundException;
import com.chatapp.repository.GroupMemberRepository;
import com.chatapp.repository.GroupRepository;
import com.chatapp.repository.UserRepository;

@Service
public class GroupService {

    private final GroupRepository groupRepository;
    private final GroupMemberRepository groupMemberRepository;
    private final UserRepository userRepository;

    public GroupService(
            GroupRepository groupRepository,
            GroupMemberRepository groupMemberRepository,
            UserRepository userRepository) {

        this.groupRepository = groupRepository;
        this.groupMemberRepository = groupMemberRepository;
        this.userRepository = userRepository;
    }

    @Transactional
    public ChatGroup createGroup(String name, Long createdByUserId, String groupImage) {

        User creator = userRepository.findById(createdByUserId)
                .orElseThrow(() ->
                        new UserNotFoundException(
                                "User not found with id: " + createdByUserId));

        ChatGroup group = new ChatGroup();
        group.setName(name);
        group.setCreatedBy(creator);
        group.setGroupImage(groupImage);

        ChatGroup savedGroup = groupRepository.save(group);

        GroupMember creatorMember = new GroupMember();
        creatorMember.setGroup(savedGroup);
        creatorMember.setUser(creator);

        groupMemberRepository.save(creatorMember);

        return savedGroup;
    }

    public List<ChatGroup> getAllGroups() {
        return groupRepository.findAll();
    }

    @Transactional
    public GroupMember addMember(Long groupId, Long userId) {

        ChatGroup group = groupRepository.findById(groupId)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Group not found with id: " + groupId));

        User user = userRepository.findById(userId)
                .orElseThrow(() ->
                        new UserNotFoundException(
                                "User not found with id: " + userId));

        if (groupMemberRepository.existsByGroupIdAndUserId(groupId, userId)) {
            throw new IllegalArgumentException(
                    "User is already a member of this group");
        }

        GroupMember member = new GroupMember();
        member.setGroup(group);
        member.setUser(user);

        return groupMemberRepository.save(member);
    }

    public List<GroupMember> getGroupMembers(Long groupId) {
        return groupMemberRepository.findByGroupId(groupId);
    }
}