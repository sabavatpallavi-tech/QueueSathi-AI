
package com.queuesathi.queuesathi;

import org.springframework.web.bind.annotation.*;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientResponseException;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/sarvam")
@CrossOrigin(origins = {
        "http://127.0.0.1:5500",
        "http://localhost:5500"
})
public class SarvamChatController {

    private final RestClient restClient;

    public SarvamChatController() {
        this.restClient = RestClient.builder()
                .baseUrl("https://api.sarvam.ai")
                .build();
    }

    @PostMapping("/chat")
    public ResponseEntity<Map<String, Object>> chat(
            @RequestBody Map<String, String> request) {

        String apiKey = System.getenv("SARVAM_API_KEY");

        if (apiKey == null || apiKey.isBlank()) {
            return ResponseEntity.internalServerError().body(
                    Map.of("error", "Sarvam API key is not configured.")
            );
        }

        String userMessage = request.get("message");

        if (userMessage == null || userMessage.isBlank()) {
            return ResponseEntity.badRequest().body(
                    Map.of("error", "Please enter a message.")
            );
        }

        if (userMessage.length() > 2000) {
            return ResponseEntity.badRequest().body(
                    Map.of("error", "Message is too long.")
            );
        }

        String systemPrompt = """
                You are QueueSathi AI, a friendly queue management assistant.

                Help customers with:
                1. Hospital, Bank and Government Office token queries.
                2. Explaining how token booking works.
                3. Explaining queue position and waiting time.
                4. Answering questions about QueueSathi.

                Reply in the same language used by the customer.
                Support English, Telugu and Hindi.
                Keep answers short, simple and polite.

                IMPORTANT:
                You cannot actually book tokens or check live queue status yet.
                Never claim that a token has been booked.
                Never invent token numbers, queue positions or waiting times.
                If a customer wants to book a token, explain that they can
                use the QueueSathi token booking feature.
                """;

        List<Map<String, String>> messages = List.of(
                Map.of(
                        "role", "system",
                        "content", systemPrompt
                ),
                Map.of(
                        "role", "user",
                        "content", userMessage
                )
        );

        Map<String, Object> body = Map.of(
                "model", "sarvam-105b-conversations",
                "messages", messages,
                "temperature", 0.4,
                "max_tokens", 300
        );

        try {
            Map response = restClient.post()
                    .uri("/v2/chat/completions")
                    .header("api-subscription-key", apiKey)
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(body)
                    .retrieve()
                    .body(Map.class);

            List choices = (List) response.get("choices");

            Map firstChoice = (Map) choices.get(0);
            Map message = (Map) firstChoice.get("message");

            String reply = (String) message.get("content");

            return ResponseEntity.ok(
                    Map.of(
                            "reply", reply,
                            "model", "sarvam-105b-conversations"
                    )
            );

        } catch (RestClientResponseException exception) {

            return ResponseEntity.status(exception.getStatusCode()).body(
                    Map.of(
                            "error", "Sarvam AI request failed.",
                            "details", exception.getResponseBodyAsString()
                    )
            );

        } catch (Exception exception) {

            return ResponseEntity.internalServerError().body(
                    Map.of(
                            "error", "Unable to get AI response.",
                            "details", exception.getMessage() == null
                                    ? "Unknown error"
                                    : exception.getMessage()
                    )
            );
        }
    }
}
