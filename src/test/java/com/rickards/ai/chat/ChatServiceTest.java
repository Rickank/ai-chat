package com.rickards.ai.chat;

import com.github.tomakehurst.wiremock.WireMockServer;
import com.github.tomakehurst.wiremock.core.WireMockConfiguration;
import com.rickards.ai.chat.service.ChatService;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.TestPropertySource;

import static com.github.tomakehurst.wiremock.client.WireMock.*;
import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@TestPropertySource(properties = {
        "openrouter.api.url=http://localhost:8089/chat/completions",
        "openrouter.api.key=test-key"
})
class ChatServiceTest {

    private WireMockServer wireMockServer;

    @Autowired
    private ChatService chatService;

    @BeforeEach
    void setUp() {
        wireMockServer = new WireMockServer(WireMockConfiguration.wireMockConfig().port(8089));
        wireMockServer.start();
        configureFor("localhost", 8089);
    }

    @AfterEach
    void tearDown() {
        wireMockServer.stop();
    }

    @Test
    void shouldReturnAiResponse() {
        stubFor(post(urlEqualTo("/chat/completions"))
                .willReturn(okJson("""
                {
                    "choices": [
                        {
                            "message": {
                                "role": "assistant",
                                "content": "Hej! Jag är en gamer!"
                            }
                        }
                    ]
                }
                """)));

        String response = chatService.chat("gamer", "hej", "session-1");

        assertEquals("Hej! Jag är en gamer!", response);
    }

    @Test
    void shouldRetryOn429() {
        stubFor(post(urlEqualTo("/chat/completions"))
                .inScenario("retry")
                .whenScenarioStateIs("Started")
                .willReturn(aResponse().withStatus(429))
                .willSetStateTo("second-attempt"));

        stubFor(post(urlEqualTo("/chat/completions"))
                .inScenario("retry")
                .whenScenarioStateIs("second-attempt")
                .willReturn(okJson("""
            {
                "choices": [
                    {
                        "message": {
                            "role": "assistant",
                            "content": "Försök igen lyckades!"
                        }
                    }
                ]
            }
            """)));

        String response = chatService.chat("gamer", "hej igen", "session-2");

        assertEquals("Försök igen lyckades!", response);
    }

    @Test
    void shouldRetryOn503() {
        stubFor(post(urlEqualTo("/chat/completions"))
                .inScenario("retry-503")
                .whenScenarioStateIs("Started")
                .willReturn(aResponse().withStatus(503))
                .willSetStateTo("second-attempt"));

        stubFor(post(urlEqualTo("/chat/completions"))
                .inScenario("retry-503")
                .whenScenarioStateIs("second-attempt")
                .willReturn(okJson("""
            {
                "choices": [
                    {
                        "message": {
                            "role": "assistant",
                            "content": "503 retry lyckades!"
                        }
                    }
                ]
            }
            """)));

        String response = chatService.chat("gamer", "hej 503", "session-3");

        assertEquals("503 retry lyckades!", response);
    }
}