
package com.example.demo.dto;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class ChatMessageDto {

    Integer id;
    Integer conversationId;
    Integer senderId;
    String senderUsername;
    String content;
    LocalDateTime sentAt;
}
