package com.rickards.ai.chat.controller;

import com.rickards.ai.chat.model.ChatRequest;
import com.rickards.ai.chat.model.ChatResponse;
import com.rickards.ai.chat.service.ChatService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1")
public class ChatController {

    private final ChatService chatService;

    public ChatController(ChatService chatService) {
        this.chatService = chatService;
    }

    @PostMapping("/chat")
    public ChatResponse chat(@Valid @RequestBody ChatRequest request) {
        String response = chatService.chat(
                request.personality(),
                request.message(),
                request.sessionId()
        );
        return new ChatResponse(response);
    }
}