package com.mitrofanovbp.tigerbank.util;

import org.springframework.stereotype.Component;

import java.util.LinkedHashMap;
import java.util.Map;

@Component
public final class ScenarioTimer {
    private final Map<String, Long> lastDurationsMs = new LinkedHashMap<>();

    public <T> T measure(String name, Supplier<T> supplier) {
        long t0 = System.nanoTime();
        try {
            return supplier.get();
        } finally {
            long t1 = System.nanoTime();
            lastDurationsMs.put(name, (t1 - t0) / 1_000_000);
        }
    }

    public void measure(String name, Runnable runnable) {
        measure(name, () -> { runnable.run(); return null; });
    }

    public Map<String, Long> snapshot() {
        return Map.copyOf(lastDurationsMs);
    }

    @FunctionalInterface
    public interface Supplier<T> {
        T get();
    }
}
