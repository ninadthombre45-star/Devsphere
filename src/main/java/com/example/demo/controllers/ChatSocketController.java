
package com.example.demo.controllers;

import com.example.demo.dto.ChatSendDto;
import com.example.demo.dto.ChatMessageDto;
import com.example.demo.services.ChatService;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Controller;

@Controller
public class ChatSocketController {

    @Autowired
    ChatService chatService;

    @Autowired
    SimpMessagingTemplate messagingTemplate;


    @MessageMapping("/chat.send")
    public void sendMessage(ChatSendDto dto) {

        ChatMessageDto savedMessage =
                chatService.sendMessage(dto);

        messagingTemplate.convertAndSend(
                "/topic/conversations/"
                        + savedMessage.getConversationId(),
                savedMessage
        );
    }
}
