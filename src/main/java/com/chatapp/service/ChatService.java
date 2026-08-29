package com.chatapp.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.chatapp.dto.MessageResponse;
import com.chatapp.entity.Conversation;
import com.chatapp.entity.ConversationParticipant;
import com.chatapp.entity.Message;
import com.chatapp.entity.User;
import com.chatapp.enums.MessageStatus;
import com.chatapp.exception.UserNotFoundException;
import com.chatapp.repository.ConversationRepository;
import com.chatapp.repository.MessageRepository;
import com.chatapp.repository.UserRepository;

@Service
public class ChatService {

    private final MessageRepository messageRepository;
    private final ConversationRepository conversationRepository;
    private final UserRepository userRepository;


    public ChatService(
            MessageRepository messageRepository,
            ConversationRepository conversationRepository,
            UserRepository userRepository) {

        this.messageRepository =
                messageRepository;

        this.conversationRepository =
                conversationRepository;

        this.userRepository =
                userRepository;
    }


    /* =========================
       SAVE MESSAGE
    ========================= */

    @Transactional
    public MessageResponse saveMessage(
            Long senderId,
            Long receiverId,
            String content) {

        User sender =
                userRepository
                        .findById(senderId)
                        .orElseThrow(() ->
                                new UserNotFoundException(
                                        "Sender not found with id: "
                                                + senderId
                                ));


        User receiver =
                userRepository
                        .findById(receiverId)
                        .orElseThrow(() ->
                                new UserNotFoundException(
                                        "Receiver not found with id: "
                                                + receiverId
                                ));


        Conversation conversation =
                findOrCreateConversation(
                        sender,
                        receiver
                );


        Message message =
                new Message();

        message.setConversation(
                conversation
        );

        message.setSender(
                sender
        );

        message.setContent(
                content
        );

        message.setMessageStatus(
                MessageStatus.SENT
        );


        Message savedMessage =
                messageRepository.save(
                        message
                );


        return convertMessageToResponse(
                savedMessage
        );
    }


    /* =========================
       GET CHAT HISTORY
    ========================= */

    public List<MessageResponse> getMessages(
            Long conversationId) {

        return messageRepository
                .findByConversation_IdOrderByCreatedAtAsc(
                        conversationId
                )
                .stream()
                .map(
                        this::convertMessageToResponse
                )
                .toList();
    }


    /* =========================
       UPDATE STATUS
    ========================= */

    @Transactional
    public void updateMessageStatus(
            Long messageId,
            MessageStatus status) {

        messageRepository.updateMessageStatus(
                messageId,
                status
        );
    }


    /* =========================
       FIND OR CREATE CONVERSATION
    ========================= */

    private Conversation findOrCreateConversation(
            User user1,
            User user2) {

        List<Conversation> conversations =
                conversationRepository
                        .findConversationBetweenUsers(
                                user1.getId(),
                                user2.getId()
                        );


        if (!conversations.isEmpty()) {

            return conversations.get(0);
        }


        Conversation conversation =
                new Conversation();


        ConversationParticipant participant1 =
                new ConversationParticipant(
                        conversation,
                        user1
                );


        ConversationParticipant participant2 =
                new ConversationParticipant(
                        conversation,
                        user2
                );


        conversation.getParticipants()
                .add(participant1);


        conversation.getParticipants()
                .add(participant2);


        return conversationRepository
                .save(conversation);
    }


    /* =========================
       MARK AS DELIVERED
    ========================= */

    @Transactional
    public void markMessageAsDelivered(
            Long messageId) {

        Message message =
                messageRepository
                        .findById(messageId)
                        .orElseThrow(() ->
                                new RuntimeException(
                                        "Message not found"
                                ));


        if (message.getMessageStatus()
                == MessageStatus.SENT) {

            message.setMessageStatus(
                    MessageStatus.DELIVERED
            );

            messageRepository.save(
                    message
            );
        }
    }


    /* =========================
       MARK AS READ
    ========================= */

    @Transactional
    public void markMessageAsRead(
            Long messageId) {

        Message message =
                messageRepository
                        .findById(messageId)
                        .orElseThrow(() ->
                                new RuntimeException(
                                        "Message not found"
                                ));


        if (message.getMessageStatus()
                != MessageStatus.READ) {

            message.setMessageStatus(
                    MessageStatus.READ
            );

            messageRepository.save(
                    message
            );
        }
    }


    /* =========================
       GET MESSAGE BY ID
    ========================= */

    @Transactional(readOnly = true)
    public Message getMessageById(
            Long messageId) {

        return messageRepository
                .findById(messageId)
                .orElseThrow(() ->
                        new RuntimeException(
                                "Message not found"
                        ));
    }


    /* =========================
       CONVERT TO RESPONSE
    ========================= */

    public MessageResponse convertMessageToResponse(
            Message message) {

        return new MessageResponse(
                message.getId(),
                message.getConversation().getId(),
                message.getSender().getId(),
                message.getSender().getUsername(),
                message.getContent(),
                message.getMessageStatus(),
                message.getCreatedAt()
        );
    }
}