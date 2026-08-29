package com.chatapp.dto;

public class MessageStatusRequest {

    private Long messageId;

    public MessageStatusRequest() {
    }

    public Long getMessageId() {
        return messageId;
    }

    public void setMessageId(Long messageId) {
        this.messageId = messageId;
    }
}