package com.chatapp.websocket;

import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.messaging.SessionConnectedEvent;
import org.springframework.web.socket.messaging.SessionDisconnectEvent;

@Component
public class WebSocketEventListener {

    @EventListener
    public void handleWebSocketConnectListener(
            SessionConnectedEvent event) {

        System.out.println(
                "WebSocket CONNECTED | USER = "
                + event.getUser()
        );
    }

    @EventListener
    public void handleWebSocketDisconnectListener(
            SessionDisconnectEvent event) {

        System.out.println(
                "WebSocket DISCONNECTED | USER = "
                + event.getUser()
        );
    }
}