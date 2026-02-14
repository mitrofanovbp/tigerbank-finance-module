package com.mitrofanovbp.tigerbank.io.format;

import com.mitrofanovbp.tigerbank.io.FinanceSnapshot;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.stereotype.Component;

@Component
public final class YamlSnapshotCodec implements SnapshotFormatCodec {
    private final ObjectMapper mapper = JacksonCodecs.yamlMapper();

    @Override
    public SnapshotFormat format() {
        return SnapshotFormat.YAML;
    }

    @Override
    public String serialize(FinanceSnapshot snapshot) {
        try {
            return mapper.writeValueAsString(snapshot);
        } catch (Exception e) {
            throw new IllegalStateException("YAML serialize failed", e);
        }
    }

    @Override
    public FinanceSnapshot deserialize(String text) {
        try {
            return mapper.readValue(text, FinanceSnapshot.class);
        } catch (Exception e) {
            throw new IllegalStateException("YAML deserialize failed", e);
        }
    }
}
