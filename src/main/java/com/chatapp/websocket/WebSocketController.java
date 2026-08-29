package com.chatapp.websocket;

import java.security.Principal;

import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Controller;
import com.chatapp.dto.MessageStatusRequest;
import com.chatapp.dto.MessageRequest;
import com.chatapp.dto.MessageResponse;
import com.chatapp.entity.Message;
import com.chatapp.entity.User;
import com.chatapp.repository.UserRepository;
import com.chatapp.service.ChatService;

@Controller
public class WebSocketController {

    private final ChatService chatService;
    private final SimpMessagingTemplate messagingTemplate;
    private final UserRepository userRepository;

    public WebSocketController(
            ChatService chatService,
            SimpMessagingTemplate messagingTemplate,
            UserRepository userRepository) {

        this.chatService = chatService;
        this.messagingTemplate = messagingTemplate;
        this.userRepository = userRepository;
    }


    /* =========================
       SEND MESSAGE
    ========================= */

    @MessageMapping("/chat.send")
    public void sendMessage(
            MessageRequest request,
            Principal principal) {

        System.out.println(
                "===== SEND MESSAGE METHOD CALLED ====="
        );

        System.out.println(
                "PRINCIPAL: " + principal.getName()
        );

        User sender = userRepository
                .findByUsername(principal.getName())
                .orElseThrow(() ->
                        new RuntimeException(
                                "Sender not found"
                        ));

        MessageResponse response =
                chatService.saveMessage(
                        sender.getId(),
                        request.getReceiverId(),
                        request.getContent()
                );

        User receiver = userRepository
                .findById(
                        request.getReceiverId()
                )
                .orElseThrow(() ->
                        new RuntimeException(
                                "Receiver not found"
                        ));


        // Send message to receiver
        messagingTemplate.convertAndSendToUser(
                receiver.getUsername(),
                "/queue/messages",
                response
        );


        // Send message back to sender
        // so sender sees it immediately
        messagingTemplate.convertAndSendToUser(
                sender.getUsername(),
                "/queue/messages",
                response
        );
    }


    /* =========================
       MARK AS DELIVERED
    ========================= */

    @MessageMapping("/chat.delivered")
    public void markMessageAsDelivered(
            MessageStatusRequest request,
            Principal principal) {

        Long messageId = request.getMessageId();

        System.out.println(
                "===== MESSAGE DELIVERED ====="
        );

        System.out.println(
                "Message ID: " + messageId
        );

        System.out.println(
                "Receiver: " + principal.getName()
        );

        chatService.markMessageAsDelivered(
                messageId
        );

        Message message =
                chatService.getMessageById(
                        messageId
                );

        MessageResponse response =
                chatService.convertMessageToResponse(
                        message
                );

        messagingTemplate.convertAndSendToUser(
                message.getSender().getUsername(),
                "/queue/message-status",
                response
        );
    }

    /* =========================
       MARK AS READ
    ========================= */

    @MessageMapping("/chat.read")
    public void markMessageAsRead(
            Long messageId,
            Principal principal) {

        System.out.println(
                "===== MESSAGE READ ====="
        );

        System.out.println(
                "Message ID: " + messageId
        );

        System.out.println(
                "Reader: " + principal.getName()
        );


        chatService.markMessageAsRead(
                messageId
        );


        Message message =
                chatService.getMessageById(
                        messageId
                );


        MessageResponse response =
                chatService.convertMessageToResponse(
                        message
                );


        // Notify original sender
        messagingTemplate.convertAndSendToUser(
                message.getSender().getUsername(),
                "/queue/message-status",
                response
        );
    }
}