
package com.queuesathi.queuesathi;

import org.springframework.web.bind.annotation.*;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientResponseException;

import java.util.Map;
import java.util.Set;

@RestController
@RequestMapping("/api/sarvam")
@CrossOrigin(origins = {
        "http://127.0.0.1:5500",
        "http://localhost:5500"
})
public class MayuraController {

    private final RestClient restClient;

    private static final Set<String> LANGUAGES = Set.of(
            "en-IN", "te-IN", "hi-IN", "ta-IN",
            "kn-IN", "ml-IN", "bn-IN", "gu-IN",
            "mr-IN", "pa-IN", "od-IN"
    );

    public MayuraController() {
        this.restClient = RestClient.builder()
                .baseUrl("https://api.sarvam.ai")
                .build();
    }

    @PostMapping("/translate")
    public ResponseEntity<Map<String, Object>> translateText(
            @RequestBody Map<String, String> request) {

        String apiKey = System.getenv("SARVAM_API_KEY");

        if (apiKey == null || apiKey.isBlank()) {
            return ResponseEntity.internalServerError().body(
                    Map.of("message", "Sarvam API key is not configured.")
            );
        }

        String input = request.get("input");
        String sourceLanguage = request.get("sourceLanguageCode");
        String targetLanguage = request.get("targetLanguageCode");

        if (input == null || input.isBlank()) {
            return ResponseEntity.badRequest().body(
                    Map.of("message", "Input text is required.")
            );
        }

        if (input.length() > 1000) {
            return ResponseEntity.badRequest().body(
                    Map.of("message", "Input cannot exceed 1000 characters.")
            );
        }

        if (sourceLanguage == null || sourceLanguage.isBlank()) {
            sourceLanguage = "auto";
        }

        if (targetLanguage == null || !LANGUAGES.contains(targetLanguage)) {
            return ResponseEntity.badRequest().body(
                    Map.of("message", "Invalid target language.")
            );
        }

        if (!sourceLanguage.equals("auto")
                && !LANGUAGES.contains(sourceLanguage)) {
            return ResponseEntity.badRequest().body(
                    Map.of("message", "Invalid source language.")
            );
        }

        if (!sourceLanguage.equals("auto")
                && sourceLanguage.equals(targetLanguage)) {
            return ResponseEntity.badRequest().body(
                    Map.of("message", "Source and target languages must differ.")
            );
        }

        Map<String, Object> body = Map.of(
                "input", input,
                "source_language_code", sourceLanguage,
                "target_language_code", targetLanguage,
                "model", "mayura:v1",
                "mode", "modern-colloquial",
                "output_script", "fully-native",
                "numerals_format", "international"
        );

        try {
            Map response = restClient.post()
                    .uri("/translate")
                    .header("api-subscription-key", apiKey)
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(body)
                    .retrieve()
                    .body(Map.class);

            return ResponseEntity.ok(response);

        } catch (RestClientResponseException exception) {

            return ResponseEntity.status(exception.getStatusCode()).body(
                    Map.of(
                            "message", "Mayura translation request failed.",
                            "details", exception.getResponseBodyAsString()
                    )
            );

        } catch (Exception exception) {

            return ResponseEntity.internalServerError().body(
                    Map.of(
                            "message", "Unable to translate text.",
                            "details", exception.getMessage() == null
                                    ? "Unknown error"
                                    : exception.getMessage()
                    )
            );
        }
    }
}
