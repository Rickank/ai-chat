package com.rickards.ai.chat.service;

import com.rickards.ai.chat.model.OpenRouterRequest;
import com.rickards.ai.chat.model.OpenRouterResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import java.util.List;

@Service
public class ChatService {

    @Value("${openrouter.api.key}")
    private String apiKey;

    @Value("${openrouter.api.url}")
    private String apiUrl;

    private final RestClient restClient = RestClient.create();

    public String getSystemPrompt(String personality) {
        return switch (personality) {
            case "gamer" -> "Du är en kroniskt online gamer som använder mycket 1337-speak.";
            case "coder" -> "Du är en erfaren programmerare som ger korta och tekniska svar.";
            default -> "Du är en hjälpsam assistent som svarar neutralt och kort.";
        };
    }

    public String chat(String personality, String message, String sessionId) {
        String systemPrompt = getSystemPrompt(personality);

        var messages = List.of(
                new OpenRouterRequest.Message("system", systemPrompt),
                new OpenRouterRequest.Message("user", message)
        );

        var request = new OpenRouterRequest("nvidia/nemotron-3-super-120b-a12b:freee", messages);

        OpenRouterResponse response = restClient.post()
                .uri(apiUrl)
                .header("Authorization", "Bearer " + apiKey)
                .header("Content-Type", "application/json")
                .body(request)
                .retrieve()
                .body(OpenRouterResponse.class);

        return response.choices().get(0).message().content();
    }
}