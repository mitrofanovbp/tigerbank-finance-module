package com.mitrofanovbp.tigerbank.io.format;

import com.mitrofanovbp.tigerbank.io.FinanceSnapshot;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.stereotype.Component;

@Component
public final class JsonSnapshotCodec implements SnapshotFormatCodec {
    private final ObjectMapper mapper = JacksonCodecs.jsonMapper();

    @Override
    public SnapshotFormat format() {
        return SnapshotFormat.JSON;
    }

    @Override
    public String serialize(FinanceSnapshot snapshot) {
        try {
            return mapper.writerWithDefaultPrettyPrinter().writeValueAsString(snapshot);
        } catch (JsonProcessingException e) {
            throw new IllegalStateException("JSON serialize failed", e);
        }
    }

    @Override
    public FinanceSnapshot deserialize(String text) {
        try {
            return mapper.readValue(text, FinanceSnapshot.class);
        } catch (Exception e) {
            throw new IllegalStateException("JSON deserialize failed", e);
        }
    }
}
