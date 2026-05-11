package com.rickards.ai.chat.service;

import com.rickards.ai.chat.model.OpenRouterRequest;
import com.rickards.ai.chat.model.OpenRouterResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.retry.annotation.Backoff;
import org.springframework.retry.annotation.Retryable;
import org.springframework.stereotype.Service;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.HttpServerErrorException;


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

    private final RestClient restClient = RestClient.builder()
            .requestFactory(new SimpleClientHttpRequestFactory())
            .build();

    private final Map<String, List<OpenRouterRequest.Message>> history = new ConcurrentHashMap<>();

    public String getSystemPrompt(String personality) {
        return switch (personality) {
            case "gamer" -> "Du är en kroniskt online gamer som använder mycket 1337-speak.";
            case "coder" -> "Du är en erfaren programmerare som ger korta och tekniska svar.";
            default -> "Du är en hjälpsam assistent som svarar neutralt och kort.";
        };
    }

    @Retryable(
            retryFor = {
                    HttpClientErrorException.TooManyRequests.class,
                    HttpServerErrorException.ServiceUnavailable.class
            },
            maxAttempts = 3,
            backoff = @Backoff(delay = 2000, multiplier = 2)
    )
    public String chat(String personality, String message, String sessionId) {
        String systemPrompt = getSystemPrompt(personality);

        List<OpenRouterRequest.Message> messages = history.computeIfAbsent(
                sessionId, k -> new ArrayList<>()
        );

        messages.add(new OpenRouterRequest.Message("user", message));

        List<OpenRouterRequest.Message> fullMessages = new ArrayList<>();
        fullMessages.add(new OpenRouterRequest.Message("system", systemPrompt));
        fullMessages.addAll(messages);

        var request = new OpenRouterRequest("meta-llama/llama-3.3-70b-instruct", fullMessages);

        OpenRouterResponse response = restClient.post()
                .uri(apiUrl)
                .header("Authorization", "Bearer " + apiKey)
                .header("Content-Type", "application/json")
                .body(request)
                .retrieve()
                .body(OpenRouterResponse.class);

        String reply = response.choices().get(0).message().content();
        messages.add(new OpenRouterRequest.Message("assistant", reply));

        return reply;
    }
}