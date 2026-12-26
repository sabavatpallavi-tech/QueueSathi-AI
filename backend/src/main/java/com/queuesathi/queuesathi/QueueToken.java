
package com.queuesathi.queuesathi;

import jakarta.persistence.*;

@Entity
@Table(name = "queue_tokens")
public class QueueToken {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private int tokenNumber;

    private String customerName;

    private String service;

    private String status;

    public QueueToken() {
    }

    public QueueToken(
            int tokenNumber,
            String customerName,
            String service) {

        this.tokenNumber = tokenNumber;
        this.customerName = customerName;
        this.service = service;
        this.status = "WAITING";
    }

    public Long getId() {
        return id;
    }

    public int getTokenNumber() {
        return tokenNumber;
    }

    public String getCustomerName() {
        return customerName;
    }

    public String getService() {
        return service;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }
}
