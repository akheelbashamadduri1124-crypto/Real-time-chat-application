package com.chatapp.config;

import org.springframework.messaging.Message;
import org.springframework.messaging.MessageChannel;
import org.springframework.messaging.simp.stomp.StompCommand;
import org.springframework.messaging.simp.stomp.StompHeaderAccessor;
import org.springframework.messaging.support.ChannelInterceptor;
import org.springframework.messaging.support.MessageHeaderAccessor;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Component;

import com.chatapp.security.JwtService;

@Component
public class JwtChannelInterceptor implements ChannelInterceptor {

    private final JwtService jwtService;

    public JwtChannelInterceptor(JwtService jwtService) {
        this.jwtService = jwtService;
    }

    @Override
    public Message<?> preSend(
            Message<?> message,
            MessageChannel channel) {

        StompHeaderAccessor accessor =
                MessageHeaderAccessor.getAccessor(
                        message,
                        StompHeaderAccessor.class
                );

        if (accessor == null) {
            return message;
        }

        StompCommand command = accessor.getCommand();

        System.out.println(
                "STOMP COMMAND: " + command
                + " | USER BEFORE: " + accessor.getUser()
        );

        if (StompCommand.CONNECT.equals(command)) {

            String authorization =
                    accessor.getFirstNativeHeader("Authorization");

            System.out.println(
                    "Authentication header: " + authorization
            );

            if (authorization != null
                    && authorization.startsWith("Bearer ")) {

                String token = authorization.substring(7);

                try {

                    String username =
                            jwtService.extractUsername(token);

                    if (username != null
                            && jwtService.isTokenValid(token, username)) {

                        Authentication authentication =
                                new UsernamePasswordAuthenticationToken(
                                        username,
                                        null,
                                        null
                                );

                        accessor.setUser(authentication);

                        System.out.println(
                                "WebSocket JWT authenticated: "
                                + username
                        );
                    }

                } catch (Exception exception) {

                    System.out.println(
                            "WebSocket JWT authentication failed: "
                            + exception.getMessage()
                    );
                }
            }
        }

        System.out.println(
                "STOMP COMMAND: " + command
                + " | USER AFTER: " + accessor.getUser()
        );

        return message;
    }
}