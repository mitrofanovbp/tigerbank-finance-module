package com.mitrofanovbp.tigerbank.model;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.Objects;
import java.util.UUID;

public final class Category {
    private final UUID id;
    private final TransactionType type;
    private String name;

    @JsonCreator
    public Category(
            @JsonProperty("id") UUID id,
            @JsonProperty("type") TransactionType type,
            @JsonProperty("name") String name
    ) {
        this.id = Objects.requireNonNull(id, "id");
        this.type = Objects.requireNonNull(type, "type");
        setName(name);
    }

    public static Category create(TransactionType type, String name) {
        return new Category(UUID.randomUUID(), type, name);
    }

    public UUID getId() {
        return id;
    }

    public TransactionType getType() {
        return type;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        if (name == null || name.isBlank()) throw new IllegalArgumentException("name is required");
        this.name = name;
    }

    @Override
    public String toString() {
        return "Category{" +
                "id=" + id +
                ", type=" + type +
                ", name='" + name + '\'' +
                '}';
    }
}
