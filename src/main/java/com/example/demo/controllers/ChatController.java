
package com.example.demo.controllers;

import com.example.demo.dto.*;
import com.example.demo.services.ChatService;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/chat")
@CrossOrigin
public class ChatController {

    @Autowired
    ChatService chatService;


    // GET ALL USERS
    @GetMapping("/users/{userId}")
    public List<ChatUserDto> getUsers(
            @PathVariable Integer userId) {

        return chatService.getUsers(userId);
    }


    // GET OR CREATE CONVERSATION
    @GetMapping("/conversation")
    public ConversationDto getConversation(
            @RequestParam Integer userId,
            @RequestParam Integer otherUserId) {

        return chatService.getOrCreateConversation(
                userId, otherUserId);
    }


    // GET CHAT HISTORY
    @GetMapping("/messages/{conversationId}")
    public List<ChatMessageDto> getMessages(
            @PathVariable Integer conversationId,
            @RequestParam Integer userId) {

        return chatService.getMessages(
                conversationId, userId);
    }
}
