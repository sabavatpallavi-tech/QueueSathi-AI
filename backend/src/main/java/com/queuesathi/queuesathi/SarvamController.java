
package com.queuesathi.queuesathi;

import org.springframework.web.bind.annotation.*;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientResponseException;

import java.util.Map;

@RestController
@RequestMapping("/api/sarvam")
@CrossOrigin(origins = "http://127.0.0.1:5500")
public class SarvamController {

    private final RestClient restClient;

    public SarvamController() {
        this.restClient = RestClient.builder()
                .baseUrl("https://api.sarvam.ai")
                .build();
    }

    @PostMapping("/speak")
    public ResponseEntity<Map<String, Object>> generateSpeech(
            @RequestBody Map<String, String> request) {

        String apiKey = System.getenv("SARVAM_API_KEY");

        if (apiKey == null || apiKey.isBlank()) {
            return ResponseEntity.internalServerError().body(
                    Map.of("message", "Sarvam API key is not configured.")
            );
        }

        String text = request.get("text");
        String languageCode = request.get("languageCode");

        if (text == null || text.isBlank()) {
            return ResponseEntity.badRequest().body(
                    Map.of("message", "Text is required.")
            );
        }

        if (text.length() > 2500) {
            return ResponseEntity.badRequest().body(
                    Map.of("message", "Text cannot exceed 2500 characters.")
            );
        }

        if (languageCode == null || languageCode.isBlank()) {
            languageCode = "en-IN";
        }

        if (!languageCode.equals("en-IN")
                && !languageCode.equals("te-IN")
                && !languageCode.equals("hi-IN")) {

            return ResponseEntity.badRequest().body(
                    Map.of("message", "Unsupported language code.")
            );
        }

        String speaker = languageCode.equals("te-IN")
                ? "kavitha_te_conversation"
                : "shubh_enhi_ads";

        Map<String, Object> body = Map.of(
                "text", text,
                "language_code", languageCode,
                "model", "bulbul:v4-flash",
                "speaker", speaker
        );

        try {
            Map response = restClient.post()
                    .uri("/text-to-speech")
                    .header("api-subscription-key", apiKey)
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(body)
                    .retrieve()
                    .body(Map.class);

            return ResponseEntity.ok(response);

        } catch (RestClientResponseException exception) {
            return ResponseEntity.status(exception.getStatusCode()).body(
                    Map.of(
                            "message", "Sarvam API request failed.",
                            "details", exception.getResponseBodyAsString()
                    )
            );

        } catch (Exception exception) {
            return ResponseEntity.internalServerError().body(
                    Map.of(
                            "message", "Unable to generate speech.",
                            "details", exception.getMessage() == null
                                    ? "Unknown error"
                                    : exception.getMessage()
                    )
            );
        }
    }
}
