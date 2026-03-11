package com.smartfarmer.controller;

import com.smartfarmer.dto.AiChatRequest;
import com.smartfarmer.dto.AiChatResponse;
import com.smartfarmer.security.SecurityContextUtil;
import com.smartfarmer.service.AiChatService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/ai")
public class AiChatController {
    private final AiChatService aiChatService;

    public AiChatController(AiChatService aiChatService) {
        this.aiChatService = aiChatService;
    }

    @PostMapping("/chat")
    public AiChatResponse chat(@Valid @RequestBody AiChatRequest request) {
        SecurityContextUtil.requireRole("FARMER");
        return aiChatService.chat(SecurityContextUtil.currentUsername(), request);
    }
}

