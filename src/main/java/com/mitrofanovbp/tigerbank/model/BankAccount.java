package com.mitrofanovbp.tigerbank.model;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;
import java.math.BigDecimal;
import java.util.Objects;
import java.util.UUID;

public final class BankAccount {
    private final UUID id;
    private String name;
    private BigDecimal balance;

    @JsonCreator
    public BankAccount(
            @JsonProperty("id") UUID id,
            @JsonProperty("name") String name,
            @JsonProperty("balance") BigDecimal balance
    ) {
        this.id = Objects.requireNonNull(id, "id");
        setName(name);
        setBalance(balance);
    }

    public static BankAccount create(String name, BigDecimal initialBalance) {
        return new BankAccount(UUID.randomUUID(), name, initialBalance);
    }

    public UUID getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public BigDecimal getBalance() {
        return balance;
    }

    public void setName(String name) {
        if (name == null || name.isBlank()) throw new IllegalArgumentException("name is required");
        this.name = name;
    }

    public void setBalance(BigDecimal balance) {
        if (balance == null) throw new IllegalArgumentException("balance is required");
        this.balance = balance;
    }

    @Override
    public String toString() {
        return "BankAccount{" +
                "id=" + id +
                ", name='" + name + '\'' +
                ", balance=" + balance +
                '}';
    }
}
