package com.rickards.ai.chat.model;

public record ChatRequest(
        String personality,
        String message,
        String sessionId
) {}