
package com.queuesathi.queuesathi;

import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.http.client.MultipartBodyBuilder;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientResponseException;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.core.io.ByteArrayResource;

import java.io.IOException;
import java.util.Map;

@RestController
@RequestMapping("/api/sarvam")
@CrossOrigin(origins = "http://127.0.0.1:5500")
public class SaarasController {

    private final RestClient restClient;

    public SaarasController() {
        String apiKey = System.getenv("SARVAM_API_KEY");

        this.restClient = RestClient.builder()
                .baseUrl("https://api.sarvam.ai")
                .defaultHeader("api-subscription-key", apiKey)
                .build();
    }

    @PostMapping(
        value = "/transcribe",
        consumes = MediaType.MULTIPART_FORM_DATA_VALUE
    )
    public ResponseEntity<?> transcribe(
            @RequestParam("file") MultipartFile file) {

        if (file.isEmpty()) {
            return ResponseEntity.badRequest()
                    .body(Map.of("error", "Please upload an audio file."));
        }

        try {
            String filename = file.getOriginalFilename();

            if (filename == null || filename.isBlank()) {
                filename = "recording.wav";
            }

            String finalFilename = filename;

            ByteArrayResource audio = new ByteArrayResource(file.getBytes()) {
                @Override
                public String getFilename() {
                    return finalFilename;
                }
            };

            MultipartBodyBuilder bodyBuilder =
                    new MultipartBodyBuilder();

            bodyBuilder.part("file", audio)
                    .contentType(MediaType.APPLICATION_OCTET_STREAM);

            bodyBuilder.part("model", "saaras:v4");
            bodyBuilder.part("mode", "transcribe");

            Map response = restClient.post()
                    .uri("/speech-to-text")
                    .contentType(MediaType.MULTIPART_FORM_DATA)
                    .body(bodyBuilder.build())
                    .retrieve()
                    .body(Map.class);

            return ResponseEntity.ok(response);

        } catch (RestClientResponseException ex) {
            return ResponseEntity.status(ex.getStatusCode())
                    .body(Map.of(
                            "error",
                            ex.getResponseBodyAsString()
                    ));

        } catch (IOException ex) {
            return ResponseEntity.internalServerError()
                    .body(Map.of("error", "Unable to read audio file."));

        } catch (Exception ex) {
            return ResponseEntity.internalServerError()
                    .body(Map.of("error", ex.getMessage()));
        }
    }
}
