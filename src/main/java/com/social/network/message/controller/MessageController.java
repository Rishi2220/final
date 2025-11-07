package com.social.network.message.controller;

import com.social.network.entity.User;
import com.social.network.message.dto.MessageRequest;
import com.social.network.message.dto.MessageResponse;
import com.social.network.message.entity.Message;
import com.social.network.message.service.MessageService;
import com.social.network.repository.UserRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/messages")
public class MessageController {

    private final MessageService messageService;
    private final UserRepository userRepository;

    public MessageController(MessageService messageService, UserRepository userRepository) {
        this.messageService = messageService;
        this.userRepository = userRepository;
    }

    // ✅ Send a new message
    @PostMapping("/send")
    public ResponseEntity<MessageResponse> sendMessage(
            Authentication authentication,
            @RequestBody MessageRequest request) {

        // Get logged-in user's username
        String senderUsername = authentication.getName();

        // Find sender (logged-in user)
        User sender = userRepository.findByUsername(senderUsername)
                .orElseThrow(() -> new RuntimeException("Sender not found"));

        // Find receiver (target user)
        User receiver = userRepository.findByUsername(request.getReceiverUsername())
                .orElseThrow(() -> new RuntimeException("Receiver not found"));

        // Send message
        Message message = messageService.sendMessage(sender, receiver, request.getContent());

        // Convert to response
        MessageResponse response = new MessageResponse(
                message.getId(),
                message.getSender().getUsername(),
                message.getReceiver().getUsername(),
                message.getContent(),
                message.getTimestamp()
        );

        return ResponseEntity.ok(response);
    }

    // ✅ Get full conversation between logged-in user and another user
    @GetMapping("/conversation/{receiverUsername}")
    public ResponseEntity<List<MessageResponse>> getConversation(
            Authentication authentication,
            @PathVariable String receiverUsername) {

        String senderUsername = authentication.getName();

        User sender = userRepository.findByUsername(senderUsername)
                .orElseThrow(() -> new RuntimeException("Sender not found"));

        User receiver = userRepository.findByUsername(receiverUsername)
                .orElseThrow(() -> new RuntimeException("Receiver not found"));

        List<Message> messages = messageService.getConversation(sender, receiver);

        List<MessageResponse> responseList = messages.stream()
                .map(msg -> new MessageResponse(
                        msg.getId(),
                        msg.getSender().getUsername(),
                        msg.getReceiver().getUsername(),
                        msg.getContent(),
                        msg.getTimestamp()
                ))
                .collect(Collectors.toList());

        return ResponseEntity.ok(responseList);
    }

    // ✅ Get all messages received by the logged-in user
    @GetMapping("/received")
    public ResponseEntity<List<MessageResponse>> getReceivedMessages(Authentication authentication) {
        String receiverUsername = authentication.getName();

        User receiver = userRepository.findByUsername(receiverUsername)
                .orElseThrow(() -> new RuntimeException("Receiver not found"));

        List<Message> receivedMessages = messageService.getReceivedMessages(receiver);

        List<MessageResponse> responseList = receivedMessages.stream()
                .map(msg -> new MessageResponse(
                        msg.getId(),
                        msg.getSender().getUsername(),
                        msg.getReceiver().getUsername(),
                        msg.getContent(),
                        msg.getTimestamp()
                ))
                .collect(Collectors.toList());

        return ResponseEntity.ok(responseList);
    }
}

