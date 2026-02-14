package com.mitrofanovbp.tigerbank.model;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Objects;
import java.util.UUID;

public final class Operation {
    private final UUID id;
    private final TransactionType type;
    private final UUID bankAccountId;
    private final BigDecimal amount;
    private final LocalDate date;
    private final String description;
    private final UUID categoryId;

    @JsonCreator
    public Operation(
            @JsonProperty("id") UUID id,
            @JsonProperty("type") TransactionType type,
            @JsonProperty("bankAccountId") UUID bankAccountId,
            @JsonProperty("amount") BigDecimal amount,
            @JsonProperty("date") LocalDate date,
            @JsonProperty("description") String description,
            @JsonProperty("categoryId") UUID categoryId
    ) {
        this.id = Objects.requireNonNull(id, "id");
        this.type = Objects.requireNonNull(type, "type");
        this.bankAccountId = Objects.requireNonNull(bankAccountId, "bankAccountId");
        this.amount = validateAmount(amount);
        this.date = Objects.requireNonNull(date, "date");
        this.description = description;
        this.categoryId = Objects.requireNonNull(categoryId, "categoryId");
    }

    public static Operation create(
            TransactionType type,
            UUID bankAccountId,
            BigDecimal amount,
            LocalDate date,
            String description,
            UUID categoryId
    ) {
        return new Operation(UUID.randomUUID(), type, bankAccountId, amount, date, description, categoryId);
    }

    private static BigDecimal validateAmount(BigDecimal amount) {
        if (amount == null) throw new IllegalArgumentException("amount is required");
        if (amount.signum() <= 0) throw new IllegalArgumentException("amount must be > 0");
        return amount;
    }

    public UUID getId() { return id; }
    public TransactionType getType() { return type; }
    public UUID getBankAccountId() { return bankAccountId; }
    public BigDecimal getAmount() { return amount; }
    public LocalDate getDate() { return date; }
    public String getDescription() { return description; }
    public UUID getCategoryId() { return categoryId; }

    @Override
    public String toString() {
        return "Operation{" +
                "id=" + id +
                ", type=" + type +
                ", bankAccountId=" + bankAccountId +
                ", amount=" + amount +
                ", date=" + date +
                ", description='" + description + '\'' +
                ", categoryId=" + categoryId +
                '}';
    }
}
