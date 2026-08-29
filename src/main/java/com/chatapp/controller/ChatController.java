package com.chatapp.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.chatapp.dto.MessageResponse;
import com.chatapp.entity.Conversation;
import com.chatapp.entity.ConversationParticipant;
import com.chatapp.entity.User;
import com.chatapp.exception.UserNotFoundException;
import com.chatapp.repository.ConversationRepository;
import com.chatapp.repository.UserRepository;
import com.chatapp.service.ChatService;

@RestController
@RequestMapping("/api/messages")
public class ChatController {

    private final ChatService chatService;
    private final UserRepository userRepository;
    private final ConversationRepository conversationRepository;

    public ChatController(
            ChatService chatService,
            UserRepository userRepository,
            ConversationRepository conversationRepository) {

        this.chatService = chatService;
        this.userRepository = userRepository;
        this.conversationRepository = conversationRepository;
    }

    @GetMapping("/{userId}")
    public ResponseEntity<List<MessageResponse>> getMessages(
            @PathVariable Long userId) {

        User currentUser = userRepository.findByUsername(
                getCurrentUsername()
        ).orElseThrow(() ->
                new UserNotFoundException("Current user not found"));

        User otherUser = userRepository.findById(userId)
                .orElseThrow(() ->
                        new UserNotFoundException(
                                "User not found with id: " + userId));

        Conversation conversation =
                findConversation(currentUser, otherUser);

        if (conversation == null) {
            return ResponseEntity.ok(List.of());
        }

        return ResponseEntity.ok(
                chatService.getMessages(conversation.getId())
        );
    }

    private Conversation findConversation(
            User user1,
            User user2) {

        List<Conversation> conversations =
                conversationRepository.findAll();

        for (Conversation conversation : conversations) {

            boolean user1Present = false;
            boolean user2Present = false;

            for (ConversationParticipant participant :
                    conversation.getParticipants()) {

                if (participant.getUser().getId()
                        .equals(user1.getId())) {

                    user1Present = true;
                }

                if (participant.getUser().getId()
                        .equals(user2.getId())) {

                    user2Present = true;
                }
            }

            if (user1Present && user2Present) {
                return conversation;
            }
        }

        return null;
    }

    private String getCurrentUsername() {

        return org.springframework.security.core.context
                .SecurityContextHolder
                .getContext()
                .getAuthentication()
                .getName();
    }
}