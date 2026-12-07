package com.banking.transaction.model;

import com.banking.transaction.state.PendingState;
import com.banking.transaction.state.TransactionState;
import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.Instant;

@Entity
@Table(name = "transactions")
public class Transaction {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private Long sourceAccountId;
    private Long destinationAccountId;
    private BigDecimal amount;
    private String status;
    private String reason;
    private Instant createdAt;
    @Transient @JsonIgnore
    private TransactionState state = new PendingState();
    @Transient @JsonIgnore
    private boolean valid;

    public Transaction() {
        this.status = this.state.getStatus();
        this.createdAt = Instant.now();
    }

    public Transaction(Long srcId, Long dstId, BigDecimal amount) {
        this();
        this.sourceAccountId = srcId;
        this.destinationAccountId = dstId;
        this.amount = amount;
    }

    public void process(boolean result, String reason) {
        this.valid = result;
        this.reason = reason;
        this.state.handle(this);
    }
    public void setState(TransactionState newState) {
        if (!(this.state instanceof PendingState)) {
            throw new IllegalStateException("Final state cannot be changed");
        }
        this.state = newState;
        this.status = newState.getStatus();
    }

    public boolean isValid() { return valid; }
    public Long getId() { return id; }
    public Long getSourceAccountId() { return sourceAccountId; }
    public Long getDestinationAccountId() { return destinationAccountId; }
    public BigDecimal getAmount() { return amount; }
    public String getStatus() { return status; }
    public String getReason() { return reason; }
    public Instant getCreatedAt() { return createdAt; }
}
