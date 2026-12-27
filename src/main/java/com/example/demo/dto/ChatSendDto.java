
package com.example.demo.dto;

import lombok.Data;

@Data
public class ChatSendDto {

    Integer conversationId;
    Integer senderId;
    String content;
}
