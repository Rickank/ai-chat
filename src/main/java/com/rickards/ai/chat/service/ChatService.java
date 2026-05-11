package com.rickards.ai.chat.service;

import com.rickards.ai.chat.model.OpenRouterRequest;
import com.rickards.ai.chat.model.OpenRouterResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class ChatService {

    @Value("${openrouter.api.key}")
    private String apiKey;

    @Value("${openrouter.api.url}")
    private String apiUrl;

    private final RestClient restClient = RestClient.create();

    // Minnet, sessionId → lista av meddelanden
    private final Map<String, List<OpenRouterRequest.Message>> history = new ConcurrentHashMap<>();

    public String getSystemPrompt(String personality) {
        return switch (personality) {
            case "gamer" -> "Du är en kroniskt online gamer som använder mycket 1337-speak.";
            case "coder" -> "Du är en erfaren programmerare som ger korta och tekniska svar.";
            default -> "Du är en hjälpsam assistent som svarar neutralt och kort.";
        };
    }

    public String chat(String personality, String message, String sessionId) {
        String systemPrompt = getSystemPrompt(personality);

        // Hämta eller skapa historik för denna session
        List<OpenRouterRequest.Message> messages = history.computeIfAbsent(
                sessionId, k -> new ArrayList<>()
        );

        // Lägg till användarens meddelande
        messages.add(new OpenRouterRequest.Message("user", message));

        // Bygg hela meddelandelistan med system prompt först
        List<OpenRouterRequest.Message> fullMessages = new ArrayList<>();
        fullMessages.add(new OpenRouterRequest.Message("system", systemPrompt));
        fullMessages.addAll(messages);

        var request = new OpenRouterRequest("meta-llama/llama-3.3-70b-instruct:free", fullMessages);

        OpenRouterResponse response = restClient.post()
                .uri(apiUrl)
                .header("Authorization", "Bearer " + apiKey)
                .header("Content-Type", "application/json")
                .body(request)
                .retrieve()
                .body(OpenRouterResponse.class);

        String reply = response.choices().get(0).message().content();

        // Spara AI:ns svar i historiken
        messages.add(new OpenRouterRequest.Message("assistant", reply));

        return reply;
    }
}