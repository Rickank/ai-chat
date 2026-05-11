package com.rickards.ai.chat.model;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record ChatRequest(
        @NotBlank(message = "Personality must not be blank")
        String personality,

        @NotBlank(message = "Message must not be blank")
        String message,

        @Size(max = 64, message = "Session ID must not exceed 64 characters")
        String sessionId
) {}