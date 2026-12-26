
package com.queuesathi.queuesathi;

import org.springframework.web.bind.annotation.*;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.util.*;

@RestController
@CrossOrigin(origins = {
    "http://127.0.0.1:5500",
    "http://localhost:5500"
})
@RequestMapping("/api")
public class TokenController {

    private final QueueTokenRepository repository;

    private static final int AVERAGE_SERVICE_TIME = 5;

    private static final List<String> VALID_SERVICES = List.of(
        "Bank",
        "Hospital",
        "Government Office"
    );

    public TokenController(QueueTokenRepository repository) {
        this.repository = repository;
    }

    private boolean isValidService(String service) {
        return service != null &&
               VALID_SERVICES.contains(service.trim());
    }

    private ResponseEntity<Map<String, Object>> error(
            String message, HttpStatus status) {

        return ResponseEntity.status(status)
            .body(Map.of("message", message));
    }

    // 1. Generate a new token
    @PostMapping("/token")
    public ResponseEntity<Map<String, Object>> generateToken(
            @RequestBody Map<String, String> request) {

        if (request == null) {
            return error("Request data is required.", HttpStatus.BAD_REQUEST);
        }

        String customerName = request.get("customerName");
        String service = request.get("service");

        if (customerName == null || customerName.isBlank()) {
            return error("Customer name is required.", HttpStatus.BAD_REQUEST);
        }

        if (service == null || service.isBlank()) {
            return error("Service is required.", HttpStatus.BAD_REQUEST);
        }

        customerName = customerName.trim();
        service = service.trim();

        if (!isValidService(service)) {
            return error(
                "Choose Bank, Hospital or Government Office.",
                HttpStatus.BAD_REQUEST
            );
        }

        Optional<QueueToken> latestToken =
            repository.findTopByOrderByTokenNumberDesc();

        int tokenNumber = latestToken
            .map(token -> token.getTokenNumber() + 1)
            .orElse(101);

        QueueToken token = new QueueToken(
            tokenNumber, customerName, service
        );

        QueueToken savedToken = repository.save(token);

        return ResponseEntity.status(HttpStatus.CREATED).body(Map.of(
            "tokenNumber", savedToken.getTokenNumber(),
            "customerName", savedToken.getCustomerName(),
            "service", savedToken.getService(),
            "status", savedToken.getStatus(),
            "message", "Token booked successfully!"
        ));
    }

    // 2. Get all tokens
    @GetMapping("/tokens")
    public List<QueueToken> getAllTokens() {
        return repository.findAll();
    }

    // 3. Get details of one token
    @GetMapping("/token/{tokenNumber}")
    public ResponseEntity<?> getTokenDetails(
            @PathVariable int tokenNumber) {

        Optional<QueueToken> optionalToken =
            repository.findByTokenNumber(tokenNumber);

        if (optionalToken.isEmpty()) {
            return error("Token not found.", HttpStatus.NOT_FOUND);
        }

        return ResponseEntity.ok(optionalToken.get());
    }

    // 4. Get queue position and estimated waiting time
    @GetMapping("/token/{tokenNumber}/position")
    public ResponseEntity<Map<String, Object>> getQueuePosition(
            @PathVariable int tokenNumber) {

        Optional<QueueToken> optionalToken =
            repository.findByTokenNumber(tokenNumber);

        if (optionalToken.isEmpty()) {
            return error("Token not found.", HttpStatus.NOT_FOUND);
        }

        QueueToken token = optionalToken.get();

        if ("COMPLETED".equals(token.getStatus())) {
            return ResponseEntity.ok(Map.of(
                "tokenNumber", token.getTokenNumber(),
                "customerName", token.getCustomerName(),
                "service", token.getService(),
                "status", "COMPLETED",
                "peopleAhead", 0,
                "estimatedWaitingTime", 0,
                "message", "Your service is completed."
            ));
        }

        if ("SERVING".equals(token.getStatus())) {
            return ResponseEntity.ok(Map.of(
                "tokenNumber", token.getTokenNumber(),
                "customerName", token.getCustomerName(),
                "service", token.getService(),
                "status", "SERVING",
                "peopleAhead", 0,
                "estimatedWaitingTime", 0,
                "message", "Your turn is now. Please proceed."
            ));
        }

        long peopleAhead =
            repository.countByServiceAndTokenNumberLessThanAndStatusIn(
                token.getService(),
                token.getTokenNumber(),
                List.of("WAITING", "SERVING")
            );

        long waitingTime = peopleAhead * AVERAGE_SERVICE_TIME;

        return ResponseEntity.ok(Map.of(
            "tokenNumber", token.getTokenNumber(),
            "customerName", token.getCustomerName(),
            "service", token.getService(),
            "status", token.getStatus(),
            "peopleAhead", peopleAhead,
            "estimatedWaitingTime", waitingTime,
            "averageServiceTime", AVERAGE_SERVICE_TIME,
            "message", "Queue position retrieved successfully."
        ));
    }

    // 5. Get the complete queue for one service
    @GetMapping("/service/{service}/queue")
    public ResponseEntity<?> getServiceQueue(
            @PathVariable String service) {

        service = service.trim();

        if (!isValidService(service)) {
            return error("Invalid service name.", HttpStatus.BAD_REQUEST);
        }

        List<QueueToken> tokens =
            repository.findAllByServiceOrderByTokenNumberAsc(service);

        long waiting = repository.countByServiceAndStatus(
            service, "WAITING"
        );

        long serving = repository.countByServiceAndStatus(
            service, "SERVING"
        );

        long completed = repository.countByServiceAndStatus(
            service, "COMPLETED"
        );

        Map<String, Object> result = new LinkedHashMap<>();

        result.put("service", service);
        result.put("waitingCount", waiting);
        result.put("servingCount", serving);
        result.put("completedCount", completed);
        result.put("totalTokens", tokens.size());
        result.put("tokens", tokens);

        return ResponseEntity.ok(result);
    }

    // 6. Get queue summary for all services
    @GetMapping("/queue/summary")
    public Map<String, Object> getQueueSummary() {

        Map<String, Object> summary = new LinkedHashMap<>();

        long totalWaiting = 0;
        long totalServing = 0;
        long totalCompleted = 0;

        for (String service : VALID_SERVICES) {

            long waiting = repository.countByServiceAndStatus(
                service, "WAITING"
            );

            long serving = repository.countByServiceAndStatus(
                service, "SERVING"
            );

            long completed = repository.countByServiceAndStatus(
                service, "COMPLETED"
            );

            Map<String, Object> serviceData = new LinkedHashMap<>();

            serviceData.put("waiting", waiting);
            serviceData.put("serving", serving);
            serviceData.put("completed", completed);

            summary.put(service, serviceData);

            totalWaiting += waiting;
            totalServing += serving;
            totalCompleted += completed;
        }

        summary.put("totalWaiting", totalWaiting);
        summary.put("totalServing", totalServing);
        summary.put("totalCompleted", totalCompleted);

        return summary;
    }

    // 7. Call the next waiting customer
    @PostMapping("/service/{service}/next")
    public ResponseEntity<Map<String, Object>> callNext(
            @PathVariable String service) {

        service = service.trim();

        if (!isValidService(service)) {
            return error("Invalid service name.", HttpStatus.BAD_REQUEST);
        }

        Optional<QueueToken> current = repository
            .findFirstByServiceAndStatusOrderByTokenNumberAsc(
                service, "SERVING"
            );

        if (current.isPresent()) {
            return error(
                "Complete the currently serving token first. Current token: "
                    + current.get().getTokenNumber(),
                HttpStatus.CONFLICT
            );
        }

        Optional<QueueToken> next = repository
            .findFirstByServiceAndStatusOrderByTokenNumberAsc(
                service, "WAITING"
            );

        if (next.isEmpty()) {
            return error(
                "No waiting customers in this queue.",
                HttpStatus.NOT_FOUND
            );
        }

        QueueToken token = next.get();
        token.setStatus("SERVING");

        QueueToken savedToken = repository.save(token);

        return ResponseEntity.ok(Map.of(
            "message", "Customer is now being served!",
            "tokenNumber", savedToken.getTokenNumber(),
            "customerName", savedToken.getCustomerName(),
            "service", savedToken.getService(),
            "status", savedToken.getStatus()
        ));
    }

    // 8. Get currently serving customer
    @GetMapping("/service/{service}/serving")
    public ResponseEntity<?> getCurrentlyServing(
            @PathVariable String service) {

        service = service.trim();

        if (!isValidService(service)) {
            return error("Invalid service name.", HttpStatus.BAD_REQUEST);
        }

        Optional<QueueToken> current = repository
            .findFirstByServiceAndStatusOrderByTokenNumberAsc(
                service, "SERVING"
            );

        if (current.isEmpty()) {
            return ResponseEntity.ok(Map.of(
                "service", service,
                "status", "IDLE",
                "message", "No customer is currently being served."
            ));
        }

        QueueToken token = current.get();

        return ResponseEntity.ok(Map.of(
            "tokenNumber", token.getTokenNumber(),
            "customerName", token.getCustomerName(),
            "service", token.getService(),
            "status", token.getStatus()
        ));
    }

    // 9. Complete a serving token
    @PutMapping("/token/{tokenNumber}/complete")
    public ResponseEntity<Map<String, Object>> completeToken(
            @PathVariable int tokenNumber) {

        Optional<QueueToken> optionalToken =
            repository.findByTokenNumber(tokenNumber);

        if (optionalToken.isEmpty()) {
            return error("Token not found.", HttpStatus.NOT_FOUND);
        }

        QueueToken token = optionalToken.get();

        if (!"SERVING".equals(token.getStatus())) {
            return error(
                "Only a currently serving token can be completed.",
                HttpStatus.CONFLICT
            );
        }

        token.setStatus("COMPLETED");
        repository.save(token);

        return ResponseEntity.ok(Map.of(
            "message", "Token completed successfully!",
            "tokenNumber", token.getTokenNumber(),
            "customerName", token.getCustomerName(),
            "service", token.getService(),
            "status", token.getStatus()
        ));
    }
}
