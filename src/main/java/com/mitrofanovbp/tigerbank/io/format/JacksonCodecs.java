package com.mitrofanovbp.tigerbank.io.format;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.dataformat.yaml.YAMLFactory;

public final class JacksonCodecs {
    private JacksonCodecs() {}

    public static ObjectMapper jsonMapper() {
        return new ObjectMapper().findAndRegisterModules();
    }

    public static ObjectMapper yamlMapper() {
        return new ObjectMapper(new YAMLFactory()).findAndRegisterModules();
    }
}
