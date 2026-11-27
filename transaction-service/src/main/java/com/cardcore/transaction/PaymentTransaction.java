package com.cardcore.transaction;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.Instant;

@Entity
@Table(name = "transactions")
public class PaymentTransaction {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "event_id")
    private String eventId;

    @Column(name = "masked_number")
    private String maskedNumber;

    private BigDecimal amount;

    private String status;

    @Column(name = "created_at")
    private Instant createdAt;

    protected PaymentTransaction() {
    }

    public PaymentTransaction(String eventId, String maskedNumber, BigDecimal amount, String status) {
        this.eventId = eventId;
        this.maskedNumber = maskedNumber;
        this.amount = amount;
        this.status = status;
        this.createdAt = Instant.now();
    }

    public Long getId() { return id; }
    public String getEventId() { return eventId; }
    public String getMaskedNumber() { return maskedNumber; }
    public BigDecimal getAmount() { return amount; }
    public String getStatus() { return status; }
    public Instant getCreatedAt() { return createdAt; }
}