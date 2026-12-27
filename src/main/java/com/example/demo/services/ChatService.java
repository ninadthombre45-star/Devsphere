
package com.example.demo.services;

import com.example.demo.dto.*;
import com.example.demo.models.*;
import com.example.demo.repositories.*;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class ChatService {

    @Autowired
    UserRepo userRepo;

    @Autowired
    ConversationRepo conversationRepo;

    @Autowired
    ChatMessageRepo chatMessageRepo;


    // =========================================
    // GET ALL USERS EXCEPT CURRENT USER
    // =========================================

    public List<ChatUserDto> getUsers(Integer currentUserId) {

        User currentUser = userRepo.findById(currentUserId)
                .orElseThrow(() ->
                        new IllegalArgumentException("User not found"));

        return userRepo.findAll()
                .stream()
                .filter(user ->
                        !user.getId().equals(currentUser.getId()))
                .map(user -> {

                    ChatUserDto dto = new ChatUserDto();

                    dto.setId(user.getId());
                    dto.setUsername(user.getUsername());
                    dto.setFullName(user.getFullName());

                    Integer unreadCount =
                            chatMessageRepo.countUnreadMessagesFromSenderToReceiver(
                                    user.getId(),
                                    currentUserId
                            );

                    dto.setUnreadCount(unreadCount);

                    return dto;

                })
                .toList();
    }


    // =========================================
    // FIND OR CREATE CONVERSATION
    // =========================================

    @Transactional
    public ConversationDto getOrCreateConversation(
            Integer userId,
            Integer otherUserId) {

        if (userId.equals(otherUserId)) {
            throw new IllegalArgumentException(
                    "You cannot chat with yourself");
        }

        User userOne = userRepo.findById(userId)
                .orElseThrow(() ->
                        new IllegalArgumentException("User not found"));

        User userTwo = userRepo.findById(otherUserId)
                .orElseThrow(() ->
                        new IllegalArgumentException("Other user not found"));

        Integer firstId = Math.min(userId, otherUserId);
        Integer secondId = Math.max(userId, otherUserId);

        Conversation conversation =
                conversationRepo
                        .findByUserOne_IdAndUserTwo_Id(
                                firstId, secondId)
                        .orElse(null);

        if (conversation == null) {

            conversation = new Conversation();

            conversation.setUserOne(
                    userId.equals(firstId) ? userOne : userTwo);

            conversation.setUserTwo(
                    userId.equals(secondId) ? userOne : userTwo);

            conversation.setCreatedAt(LocalDateTime.now());

            conversation = conversationRepo.save(conversation);
        }

        User otherUser = userId.equals(userOne.getId())
                ? userTwo : userOne;

        ConversationDto dto = new ConversationDto();

        dto.setId(conversation.getId());
        dto.setOtherUserId(otherUser.getId());
        dto.setOtherUsername(otherUser.getUsername());
        dto.setOtherFullName(otherUser.getFullName());

        return dto;
    }


    // =========================================
    // GET CHAT HISTORY AND MARK AS SEEN
    // =========================================

    @Transactional
    public List<ChatMessageDto> getMessages(
            Integer conversationId,
            Integer userId) {

        Conversation conversation =
                conversationRepo.findById(conversationId)
                        .orElseThrow(() ->
                                new IllegalArgumentException(
                                        "Conversation not found"));

        boolean isParticipant =
                conversation.getUserOne().getId().equals(userId)
                        || conversation.getUserTwo().getId().equals(userId);

        if (!isParticipant) {
            throw new IllegalArgumentException(
                    "You are not part of this conversation");
        }

        List<ChatMessage> messages =
                chatMessageRepo
                        .findByConversation_IdOrderBySentAtAsc(
                                conversationId);

        // Mark received messages as seen
        for (ChatMessage message : messages) {

            boolean receivedByCurrentUser =
                    !message.getSender().getId().equals(userId);

            if (receivedByCurrentUser && !message.isSeen()) {
                message.setSeen(true);
            }
        }

        chatMessageRepo.saveAll(messages);

        return messages.stream()
                .map(this::convertToDto)
                .toList();
    }


    // =========================================
    // SAVE MESSAGE
    // =========================================

    @Transactional
    public ChatMessageDto sendMessage(ChatSendDto dto) {

        if (dto.getContent() == null
                || dto.getContent().isBlank()) {

            throw new IllegalArgumentException(
                    "Message cannot be empty");
        }

        String content = dto.getContent().trim();

        if (content.length() > 2000) {
            throw new IllegalArgumentException(
                    "Message cannot exceed 2000 characters");
        }

        Conversation conversation =
                conversationRepo.findById(dto.getConversationId())
                        .orElseThrow(() ->
                                new IllegalArgumentException(
                                        "Conversation not found"));

        User sender = userRepo.findById(dto.getSenderId())
                .orElseThrow(() ->
                        new IllegalArgumentException("Sender not found"));

        boolean isParticipant =
                conversation.getUserOne().getId()
                        .equals(sender.getId())
                        || conversation.getUserTwo().getId()
                        .equals(sender.getId());

        if (!isParticipant) {
            throw new IllegalArgumentException(
                    "Sender does not belong to this conversation");
        }

        ChatMessage message = new ChatMessage();

        message.setConversation(conversation);
        message.setSender(sender);
        message.setContent(content);
        message.setSentAt(LocalDateTime.now());

        // New messages are always unseen initially
        message.setSeen(false);

        ChatMessage savedMessage =
                chatMessageRepo.save(message);

        return convertToDto(savedMessage);
    }


    // =========================================
    // ENTITY TO DTO CONVERSION
    // =========================================

    private ChatMessageDto convertToDto(ChatMessage message) {

        ChatMessageDto dto = new ChatMessageDto();

        dto.setId(message.getId());

        dto.setConversationId(
                message.getConversation().getId());

        dto.setSenderId(message.getSender().getId());

        dto.setSenderUsername(
                message.getSender().getUsername());

        dto.setContent(message.getContent());
        dto.setSentAt(message.getSentAt());

        return dto;
    }
}
