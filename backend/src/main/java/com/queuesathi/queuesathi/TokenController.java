
package com.queuesathi.queuesathi;

import org.springframework.web.bind.annotation.*;
import java.util.Map;
import java.util.List;
import java.util.Optional;
import java.util.Set;

@RestController
@CrossOrigin(origins = "http://127.0.0.1:5500")
@RequestMapping("/api")
public class TokenController {

    private final QueueTokenRepository repository;

    private static final int AVERAGE_SERVICE_TIME = 5;

    private static final Set<String> VALID_SERVICES = Set.of(
        "Bank",
        "Hospital",
        "Government Office"
    );

    public TokenController(QueueTokenRepository repository) {
        this.repository = repository;
    }

    // Validate service name
    private boolean isValidService(String service) {
        return service != null &&
               VALID_SERVICES.contains(service.trim());
    }

    // Generate a new token
    @PostMapping("/token")
    public Map<String, Object> generateToken(
            @RequestBody Map<String, String> request) {

        if (request == null) {
            return Map.of("message", "Request data is required.");
        }

        String customerName = request.get("customerName");
        String service = request.get("service");

        if (customerName == null || customerName.isBlank()) {
            return Map.of("message", "Customer name is required.");
        }

        if (service == null || service.isBlank()) {
            return Map.of("message", "Service is required.");
        }

        customerName = customerName.trim();
        service = service.trim();

        if (!isValidService(service)) {
            return Map.of(
                "message",
                "Invalid service. Choose Bank, Hospital or Government Office."
            );
        }

        // Find the latest token number
        Optional<QueueToken> latestToken =
            repository.findTopByOrderByTokenNumberDesc();

        int tokenNumber = 101;

        if (latestToken.isPresent()) {
            tokenNumber = latestToken.get().getTokenNumber() + 1;
        }

        QueueToken token = new QueueToken(
            tokenNumber,
            customerName,
            service
        );

        QueueToken savedToken = repository.save(token);

        return Map.of(
            "tokenNumber", savedToken.getTokenNumber(),
            "customerName", savedToken.getCustomerName(),
            "service", savedToken.getService(),
            "status", savedToken.getStatus(),
            "message", "Token saved successfully!"
        );
    }

    // Get all tokens
    @GetMapping("/tokens")
    public List<QueueToken> getAllTokens() {
        return repository.findAll();
    }

    // Get queue position and waiting time
    @GetMapping("/token/{tokenNumber}/position")
    public Map<String, Object> getQueuePosition(
            @PathVariable int tokenNumber) {

        Optional<QueueToken> optionalToken =
            repository.findByTokenNumber(tokenNumber);

        if (optionalToken.isEmpty()) {
            return Map.of("message", "Token not found");
        }

        QueueToken token = optionalToken.get();

        if ("COMPLETED".equals(token.getStatus())) {
            return Map.of(
                "tokenNumber", token.getTokenNumber(),
                "status", token.getStatus(),
                "peopleAhead", 0,
                "estimatedWaitingTime", 0,
                "message", "This token is already completed."
            );
        }

        List<String> activeStatuses = List.of(
            "WAITING",
            "SERVING"
        );

        long peopleAhead =
            repository.countByServiceAndTokenNumberLessThanAndStatusIn(
                token.getService(),
                token.getTokenNumber(),
                activeStatuses
            );

        long waitingTime = peopleAhead * AVERAGE_SERVICE_TIME;

        return Map.of(
            "tokenNumber", token.getTokenNumber(),
            "customerName", token.getCustomerName(),
            "service", token.getService(),
            "status", token.getStatus(),
            "peopleAhead", peopleAhead,
            "estimatedWaitingTime", waitingTime,
            "averageServiceTime", AVERAGE_SERVICE_TIME
        );
    }

    // Call next waiting customer
    @PostMapping("/service/{service}/next")
    public Map<String, Object> callNext(
            @PathVariable String service) {

        service = service.trim();

        if (!isValidService(service)) {
            return Map.of("message", "Invalid service name.");
        }

        Optional<QueueToken> current = repository
            .findFirstByServiceAndStatusOrderByTokenNumberAsc(
                service, "SERVING"
            );

        if (current.isPresent()) {
            return Map.of(
                "message", "Complete the currently serving token first.",
                "currentToken", current.get().getTokenNumber()
            );
        }

        Optional<QueueToken> next = repository
            .findFirstByServiceAndStatusOrderByTokenNumberAsc(
                service, "WAITING"
            );

        if (next.isEmpty()) {
            return Map.of("message", "No waiting customers in this queue.");
        }

        QueueToken token = next.get();
        token.setStatus("SERVING");
        repository.save(token);

        return Map.of(
            "message", "Customer is now being served!",
            "tokenNumber", token.getTokenNumber(),
            "customerName", token.getCustomerName(),
            "service", token.getService(),
            "status", token.getStatus()
        );
    }

    // Get currently serving customer
    @GetMapping("/service/{service}/serving")
    public Map<String, Object> getCurrentlyServing(
            @PathVariable String service) {

        service = service.trim();

        if (!isValidService(service)) {
            return Map.of("message", "Invalid service name.");
        }

        Optional<QueueToken> current = repository
            .findFirstByServiceAndStatusOrderByTokenNumberAsc(
                service, "SERVING"
            );

        if (current.isEmpty()) {
            return Map.of(
                "message",
                "No customer is currently being served."
            );
        }

        QueueToken token = current.get();

        return Map.of(
            "tokenNumber", token.getTokenNumber(),
            "customerName", token.getCustomerName(),
            "service", token.getService(),
            "status", token.getStatus()
        );
    }

    // Complete a serving token
    @PutMapping("/token/{tokenNumber}/complete")
    public Map<String, Object> completeToken(
            @PathVariable int tokenNumber) {

        Optional<QueueToken> optionalToken =
            repository.findByTokenNumber(tokenNumber);

        if (optionalToken.isEmpty()) {
            return Map.of("message", "Token not found");
        }

        QueueToken token = optionalToken.get();

        if (!"SERVING".equals(token.getStatus())) {
            return Map.of(
                "message",
                "Token is not currently being served."
            );
        }

        token.setStatus("COMPLETED");
        repository.save(token);

        return Map.of(
            "message", "Token completed successfully!",
            "tokenNumber", token.getTokenNumber(),
            "status", token.getStatus()
        );
    }
}
